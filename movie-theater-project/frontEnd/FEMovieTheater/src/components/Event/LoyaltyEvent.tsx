import React, { useEffect, useState } from "react";
import { Card, Tag, Spin, Empty, Row, Col, Tooltip, Collapse } from "antd";
import {
  apiGetAvailableLoyaltyPrograms,
  apiGetLoyaltyTiers,
} from "../../apis/modules/apiLoyalty";
import { LoyaltyProgram, LoyaltyTier } from "../../interfaces/modules/loyalty.ts";

const { Panel } = Collapse;

const LoyaltyEvent: React.FC = () => {
  const [programs, setPrograms] = useState<LoyaltyProgram[]>([]);
  const [tiers, setTiers] = useState<Record<number, LoyaltyTier[]>>({});
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      setLoading(true);
      try {
        const res = await apiGetAvailableLoyaltyPrograms(0, 3);
        const content = res?.content || [];
        setPrograms(content);
        // Fetch tiers for each program
        const tierPromises = content.map((p: LoyaltyProgram) =>
          apiGetLoyaltyTiers(p.id)
        );
        const allTiers = await Promise.all(tierPromises);
        const tierMap: Record<number, LoyaltyTier[]> = {};
        content.forEach((p: LoyaltyProgram, idx: number) => {
          tierMap[p.id] = allTiers[idx] || [];
        });
        setTiers(tierMap);
      } catch {
        setPrograms([]);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, []);

  if (loading)
    return <Spin style={{ display: "block", margin: "40px auto" }} />;
  if (!programs.length)
    return (
      <Empty
        description="Không có chương trình Loyalty nào đang diễn ra"
        style={{ margin: "40px auto" }}
      />
    );

  return (
    <div style={{ margin: "32px 0" }}>
      <h2 style={{ textAlign: "center", marginBottom: 24 }}>
        Chương trình Loyalty hiện tại
      </h2>
      <Row gutter={[32, 32]} justify="center">
        <Col xs={24} sm={20} md={16} lg={12} xl={10}>
          <Collapse
            accordion
            bordered={false}
            style={{ background: "transparent" }}
          >
            {programs.map((program) => (
              <Panel
                key={program.id}
                header={
                  <div
                    style={{
                      display: "flex",
                      alignItems: "center",
                      justifyContent: "space-between",
                    }}
                  >
                    <span style={{ fontSize: 22, fontWeight: 700 }}>
                      {program.programName}
                    </span>
                    <Tag color="green">Đang diễn ra</Tag>
                  </div>
                }
                style={{
                  borderRadius: 16,
                  marginBottom: 16,
                  background: "#fff",
                  boxShadow: "0 4px 24px #0001",
                }}
              >
                <div style={{ marginBottom: 12, color: "#555", fontSize: 16 }}>
                  {program.description}
                </div>
                <div style={{ marginBottom: 12, color: "#888", fontSize: 14 }}>
                  Từ <b>{new Date(program.startDate).toLocaleDateString()}</b>{" "}
                  đến <b>{new Date(program.endDate).toLocaleDateString()}</b>
                </div>
                <div style={{ marginTop: 18 }}>
                  <h4 style={{ marginBottom: 8 }}>Các hạng thành viên:</h4>
                  <Row gutter={[12, 12]}>
                    {(tiers[program.id] || []).map((tier) => (
                      <Col key={tier.id} span={8}>
                        <Card
                          size="small"
                          style={{
                            borderRadius: 10,
                            background: "#f6ffed",
                            border: "1px solid #b7eb8f",
                            textAlign: "center",
                          }}
                        >
                          <Tooltip
                            title={`Điểm tối thiểu: ${tier.thresholdPoints}`}
                          >
                            <div
                              style={{
                                fontWeight: 600,
                                fontSize: 16,
                                color: "#389e0d",
                              }}
                            >
                              {tier.tierName}
                            </div>
                          </Tooltip>
                          <div style={{ fontSize: 13, color: "#555" }}>
                            Từ {tier.thresholdPoints} điểm
                          </div>
                          <div
                            style={{
                              fontSize: 15,
                              color: "#fa8c16",
                              marginTop: 4,
                            }}
                          >
                            Giảm giá: <b>{tier.discountPercentage}%</b>
                          </div>
                        </Card>
                      </Col>
                    ))}
                  </Row>
                </div>
              </Panel>
            ))}
          </Collapse>
        </Col>
      </Row>
    </div>
  );
};

export default LoyaltyEvent;
