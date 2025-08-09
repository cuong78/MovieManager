import {
  UserResponse,
  CustomerDetailedResponse,
} from "../../interfaces/modules/user.ts";
import { Tag, Modal, Descriptions } from "antd";
import { formatCurrency, formatDate } from "../../utils/modules/formatValue";

interface Props {
  userDetail: UserResponse | CustomerDetailedResponse;
  visible: boolean;
  onClose: () => void;
}

const UserDetailModal: React.FC<Props> = ({ userDetail, visible, onClose }) => {
  return (
    <Modal
      title="Chi tiết khách hàng"
      open={visible}
      onCancel={() => onClose()}
      footer={null}
      width={800}
    >
      {userDetail && (
        <Descriptions bordered column={2}>
          <Descriptions.Item label="User ID" span={2}>
            {userDetail.userId}
          </Descriptions.Item>
          <Descriptions.Item label="Username">
            {userDetail.username}
          </Descriptions.Item>
          <Descriptions.Item label="Họ tên">
            {userDetail.fullName}
          </Descriptions.Item>
          <Descriptions.Item label="Email">
            {userDetail.email}
          </Descriptions.Item>
          <Descriptions.Item label="Số điện thoại">
            {userDetail.phone}
          </Descriptions.Item>
          {"identityCard" in userDetail && (
            <Descriptions.Item label="CMND/CCCD">
              {userDetail.identityCard}
            </Descriptions.Item>
          )}
          <Descriptions.Item label="Địa chỉ" span={2}>
            {userDetail.address}
          </Descriptions.Item>
          <Descriptions.Item label="Ngày sinh">
            {userDetail.dateOfBirth
              ? formatDate(userDetail.dateOfBirth)
              : "N/A"}
          </Descriptions.Item>
          <Descriptions.Item label="Trạng thái">
            <Tag color={userDetail.status === "ACTIVE" ? "green" : "red"}>
              {userDetail.status}
            </Tag>
          </Descriptions.Item>
          <Descriptions.Item label="Roles" span={2}>
            {userDetail.roles && userDetail.roles.length > 0 ? (
              userDetail.roles.map((role) => (
                <Tag
                  key={role}
                  color={
                    role === "ADMIN"
                      ? "red"
                      : role === "EMPLOYEE"
                      ? "blue"
                      : "green"
                  }
                  style={{ marginBottom: 4 }}
                >
                  {role}
                </Tag>
              ))
            ) : (
              <Tag color="default">No roles</Tag>
            )}
          </Descriptions.Item>
          {"loyaltyTier" in userDetail && (
            <Descriptions.Item label="Cấp độ thành viên">
              {userDetail.loyaltyTier || "N/A"}
            </Descriptions.Item>
          )}
          {"bookingCount" in userDetail && (
            <Descriptions.Item label="Số lần đặt vé">
              {userDetail.bookingCount}
            </Descriptions.Item>
          )}{" "}
          {"totalSpending" in userDetail && (
            <Descriptions.Item label="Tổng chi tiêu">
              {formatCurrency(userDetail.totalSpending)}
            </Descriptions.Item>
          )}{" "}
          {"lastOrderDate" in userDetail && (
            <Descriptions.Item label="Lần đặt vé cuối">
              {userDetail.lastOrderDate
                ? formatDate(userDetail.lastOrderDate)
                : "N/A"}
            </Descriptions.Item>
          )}
        </Descriptions>
      )}
    </Modal>
  );
};

export default UserDetailModal;
