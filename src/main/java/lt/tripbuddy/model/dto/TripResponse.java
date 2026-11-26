package lt.tripbuddy.model.dto;

import java.util.List;

public record TripResponse(Long id, String name, List<MemberItem> members) {
    public record MemberItem(Long id, String name) {}
}
