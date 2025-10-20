package sn.edu.isepat.Yoon.dtos.notification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationStatsDTO {

    private Long totalNotifications;

    private Long nonLues;

    private Long archivees;
}