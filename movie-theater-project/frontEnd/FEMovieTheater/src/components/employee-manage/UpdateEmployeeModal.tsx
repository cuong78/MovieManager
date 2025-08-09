import React, { useEffect, useState } from "react";
import {
  Modal,
  Form,
  Input,
  Button,
  DatePicker,
  Select,
  Row,
  Col,
  Spin,
} from "antd";
import dayjs from "dayjs";
import { useEmployeeCRUD } from "../../hooks/index.ts";
import { UpdateEmployeeRequest } from "../../interfaces/index.ts";
import { toast } from "react-toastify";

const genderOptions = [
  { value: "MALE", label: "Male" },
  { value: "FEMALE", label: "Female" },
  { value: "OTHER", label: "Other" },
];
const roleOptions = [
  { value: "ADMIN", label: "Admin" },
  { value: "EMPLOYEE", label: "Employee" },
  { value: "CUSTOMER", label: "Customer" },
];
const statusOptions = [
  { value: "ACTIVE", label: "Active" },
  { value: "INACTIVE", label: "Inactive" },
];

type Props = {
  visible: boolean;
  employeeId: string | null;
  onCancel: () => void;
  onSuccess?: () => void;
};

const UpdateEmployeeModal: React.FC<Props> = ({
  visible,
  employeeId,
  onCancel,
  onSuccess,
}) => {
  const [form] = Form.useForm();
  const {
    fetchUpdateEmployee,
    fetchEmployeeDetail,
    isLoading,
    employeeDetail,
  } = useEmployeeCRUD();
  const [loadingDetail, setLoadingDetail] = useState(false);

  // load detail when modal opens
  useEffect(() => {
    if (visible && employeeId) {
      setLoadingDetail(true);
      form.resetFields();
      fetchEmployeeDetail(employeeId).finally(() => setLoadingDetail(false));
    }
    // console.log("Helo")
  }, [visible, employeeId]);

  // populate form when detail arrives
  useEffect(() => {
    if (employeeDetail) {
      form.setFieldsValue({
        fullName: employeeDetail.fullName,
        email: employeeDetail.email,
        phone: employeeDetail.phoneNumber,
        address: employeeDetail.address,
        identityCard: employeeDetail.identityCard,
        dateOfBirth: employeeDetail.dateOfBirth
          ? dayjs(employeeDetail.dateOfBirth)
          : undefined,
        gender: employeeDetail.gender || "MALE",
        status: employeeDetail.status || "ACTIVE",
        role: employeeDetail.role || "EMPLOYEE",
        password: undefined,
        confirmPassword: undefined,
      });
    }
    // console.log("employeeDetail: ", employeeDetail)
    // console.log("form: ", form.getFieldValue('fullName'))
  }, [employeeDetail, form]);

  const onFinish = async (values: any) => {
    // console.log("Hello: ")
    if (!employeeId) {
      toast.error("Employee ID is required for update");
      return;
    }
    const updateData: UpdateEmployeeRequest = {
      fullName: values.fullName,
      email: values.email,
      phone: values.phone,
      address: values.address,
      identityCard: values.identityCard,
      dateOfBirth: dayjs(values.dateOfBirth).format("YYYY-MM-DD"),
      gender: values.gender,
      password: values.password,
      confirmPassword: values.confirmPassword,
      status: values.status,
      role: values.role,
    };

    await fetchUpdateEmployee(employeeId, updateData);
    onSuccess?.();
  };

  return (
    <Modal
      title="Update Employee"
      visible={visible}
      onCancel={onCancel}
      footer={null}
      width={800}
    >
      {loadingDetail ? (
        <div style={{ textAlign: "center", padding: "50px 0" }}>
          <Spin size="large" />
        </div>
      ) : (
        <Form
          form={form}
          layout="vertical"
          onFinish={onFinish}
          initialValues={{
            gender: "MALE",
            status: "ACTIVE",
            role: "EMPLOYEE",
          }}
        >
          <Row gutter={24}>
            <Col xs={24} md={12}>
              <Form.Item
                name="fullName"
                label="Full Name"
                rules={[{ required: true, message: "Please enter full name" }]}
              >
                <Input placeholder="Enter full name" />
              </Form.Item>

              <Form.Item
                name="email"
                label="Email"
                rules={[
                  { required: true, message: "Please enter email" },
                  { type: "email", message: "Please enter a valid email" },
                ]}
              >
                <Input placeholder="Enter email" />
              </Form.Item>

              <Form.Item
                name="phone"
                label="Phone Number"
                rules={[
                  { required: true, message: "Please enter phone number" },
                  {
                    pattern: /^[0-9+]+$/,
                    message: "Phone number can only contain digits and +",
                  },
                  {
                    min: 9,
                    message: "Phone number must be at least 9 characters",
                  },
                ]}
              >
                <Input placeholder="Enter phone number" />
              </Form.Item>

              <Form.Item
                name="identityCard"
                label="Identity Card"
                rules={[
                  {
                    required: true,
                    message: "Please enter identity card number",
                  },
                ]}
              >
                <Input placeholder="Enter identity card number" />
              </Form.Item>
            </Col>

            <Col xs={24} md={12}>
              <Form.Item
                name="address"
                label="Address"
                rules={[{ required: true, message: "Please enter address" }]}
              >
                <Input placeholder="Enter address" />
              </Form.Item>

              <Form.Item
                name="dateOfBirth"
                label="Date of Birth"
                rules={[
                  { required: true, message: "Please select date of birth" },
                ]}
              >
                <DatePicker
                  style={{ width: "100%" }}
                  format="DD/MM/YYYY"
                  disabledDate={(current) =>
                    current && current > dayjs().endOf("day")
                  }
                />
              </Form.Item>

              <Form.Item
                name="gender"
                label="Gender"
                rules={[{ required: true, message: "Please select gender" }]}
              >
                <Select options={genderOptions} />
              </Form.Item>

              <Form.Item
                name="role"
                label="Role"
                rules={[{ required: true, message: "Please select role" }]}
              >
                <Select options={roleOptions} />
              </Form.Item>

              <Form.Item
                name="status"
                label="Status"
                rules={[{ required: true, message: "Please select status" }]}
              >
                <Select options={statusOptions} />
              </Form.Item>

              <Form.Item
                name="password"
                label="Password (leave blank to keep current)"
                rules={[
                  {
                    min: 6,
                    message: "Password must be at least 6 characters",
                    required: false,
                  },
                ]}
              >
                <Input.Password placeholder="Enter new password (optional)" />
              </Form.Item>

              <Form.Item
                name="confirmPassword"
                label="Confirm Password"
                dependencies={["password"]}
                rules={[
                  ({ getFieldValue }) => ({
                    validator(_, value) {
                      if (
                        !getFieldValue("password") ||
                        !value ||
                        getFieldValue("password") === value
                      ) {
                        return Promise.resolve();
                      }
                      return Promise.reject(
                        new Error("The two passwords do not match")
                      );
                    },
                  }),
                ]}
              >
                <Input.Password placeholder="Confirm new password (if changing)" />
              </Form.Item>
            </Col>
          </Row>

          <div style={{ textAlign: "center", marginTop: "32px" }}>
            <Button onClick={onCancel}>Cancel</Button>
            <Button
              type="primary"
              htmlType="submit"
              loading={isLoading}
              size="large"
            >
              {isLoading ? "Updating..." : "Update Employee"}
            </Button>
          </div>
        </Form>
      )}
    </Modal>
  );
};

export default UpdateEmployeeModal;
