package lt.tripbuddy.debt;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public enum RemainderPolicy {

    FIRST_MEMBERS {
        @Override
        Map<Long, Long> distribute(long remainderCents, long payerId, List<Long> participants) {
            return participants.stream()
                    .limit(remainderCents)
                    .collect(Collectors.toMap(id -> id, id -> 1L));
        }
    },

    PAYER {
        @Override
        Map<Long, Long> distribute(long remainderCents, long payerId, List<Long> participants) {
            if (!participants.contains(payerId)) {
                return FIRST_MEMBERS.distribute(remainderCents, payerId, participants);
            }
            return Map.of(payerId, remainderCents);
        }
    };

    abstract Map<Long, Long> distribute(long remainderCents, long payerId, List<Long> participants);
}
