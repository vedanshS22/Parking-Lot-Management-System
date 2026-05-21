package com.smartparking.service.allocation;

import com.smartparking.domain.entity.ParkingSpot;
import com.smartparking.domain.enums.SpotType;
import com.smartparking.exception.LockAcquisitionException;
import com.smartparking.lock.DistributedLockManager;
import com.smartparking.repository.ParkingSpotRepository;
import com.smartparking.strategy.allocation.AllocationStrategyFactory;
import com.smartparking.strategy.allocation.ParkingAllocationStrategy;
import com.smartparking.validator.ParkingSpotValidator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParkingAllocationService {

    private static final Logger log = LoggerFactory.getLogger(ParkingAllocationService.class);

    private final ParkingSpotRepository parkingSpotRepository;
    private final AllocationStrategyFactory allocationStrategyFactory;
    private final DistributedLockManager lockManager;
    private final ParkingSpotValidator parkingSpotValidator;

    public ParkingAllocationService(
            ParkingSpotRepository parkingSpotRepository,
            AllocationStrategyFactory allocationStrategyFactory,
            DistributedLockManager lockManager,
            ParkingSpotValidator parkingSpotValidator) {
        this.parkingSpotRepository = parkingSpotRepository;
        this.allocationStrategyFactory = allocationStrategyFactory;
        this.lockManager = lockManager;
        this.parkingSpotValidator = parkingSpotValidator;
    }

    @Transactional
    public ParkingSpot allocateAndOccupy(SpotType spotType) {
        String lockKey = "allocate:" + spotType.name();
        if (!lockManager.tryLock(lockKey)) {
            throw new LockAcquisitionException(lockKey);
        }

        try {
            ParkingAllocationStrategy strategy = allocationStrategyFactory.resolve();
            List<ParkingSpot> candidates = parkingSpotRepository.findAvailableForUpdate(spotType);
            ParkingSpot spot = strategy.selectSpot(candidates);
            parkingSpotValidator.requireAvailableSpot(spot, spotType);

            spot.setOccupied(true);
            ParkingSpot saved = parkingSpotRepository.save(spot);

            log.info(
                    "Allocated spot type {} on floor {} spot {}",
                    spotType,
                    saved.getFloor().getFloorNumber(),
                    saved.getSpotNumber());
            return saved;
        } catch (ObjectOptimisticLockingFailureException ex) {
            log.warn("Concurrent allocation conflict for {}", spotType, ex);
            throw ex;
        } finally {
            lockManager.unlock(lockKey);
        }
    }
}
