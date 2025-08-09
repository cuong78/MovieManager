package com.group5.movietheater.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

import com.group5.movietheater.enums.LoyaltyProgramStatus;

import lombok.*;

@Entity
@Table(name = "loyalty")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Loyalty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "points_per_vnd")
    private double pointsPerVND; // E.g., 1 point per 10,000 VND spent

    @OneToMany(mappedBy = "loyaltyProgram", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LoyaltyTier> tiers = new ArrayList<>(); // Danh sách các cấp độ trong chương trình

    @Column(nullable = false)
    private String programName; // E.g., "Standard Loyalty Program"

    @Column(length = 500)
    private String description; // Description of the loyalty program

    @Column(name = "start_date")
    private LocalDate startDate; // Ngày bắt đầu hiệu lực của chương trình

    @Column(name = "end_date")
    private LocalDate endDate; // Ngày kết thúc hiệu lực của chương trình

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LoyaltyProgramStatus status; // Trạng thái của chương trình (ACTIVE, INACTIVE, DRAFT, etc.)

    // Phương thức tiện ích để thêm tier (đảm bảo thiết lập mối quan hệ hai chiều)
    public void addTier(LoyaltyTier tier) {
        if (tiers == null) {
            tiers = new ArrayList<>();
        }
        tiers.add(tier);
        tier.setLoyaltyProgram(this);
    }

    // Phương thức tiện ích để xóa tier
    public void removeTier(LoyaltyTier tier) {
        if (tiers != null) {
            tiers.remove(tier);
            tier.setLoyaltyProgram(null);
        }
    }

    public Loyalty(String programName, String description) {
        this.programName = programName;
        this.description = description;
        // Khởi tạo các giá trị khác
    }
}
