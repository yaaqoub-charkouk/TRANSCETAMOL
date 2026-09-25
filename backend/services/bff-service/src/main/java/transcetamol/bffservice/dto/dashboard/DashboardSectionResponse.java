package transcetamol.bffservice.dto.dashboard;


import lombok.AllArgsConstructor;
import lombok.Getter;
import transcetamol.bffservice.enums.DashboardSectionStatus;


@AllArgsConstructor
@Getter
public class DashboardSectionResponse<T> {

    private DashboardSectionStatus status; // available or unavailable

    private T data;
}
