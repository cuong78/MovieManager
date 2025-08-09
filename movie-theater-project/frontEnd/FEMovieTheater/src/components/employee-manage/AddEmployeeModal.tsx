import React, { useState, useEffect } from "react";
import { Modal, Form, Input, Button, DatePicker, Select, Row, Col } from "antd";
import dayjs from "dayjs";
import { AddEmployeeRequest } from "../../interfaces/index.ts";
import { useEmployeeCRUD } from "../../hooks/index.ts";
import { toast } from "react-toastify";

const genderOptions = [
  { value: "MALE", label: "Male" },
  { value: "FEMALE", label: "Female" },
  { value: "OTHER", label: "Other" },
];

type Props = {
  visible: boolean;
  onCancel: () => void;
  onSuccess?: () => void;
};

const AddEmployeeModal: React.FC<Props> = ({
  visible,
  onCancel,
  onSuccess,
}) => {
  const [form] = Form.useForm();
  const { fetchCreateEmployee, isLoading } = useEmployeeCRUD();
  const [submitting, setSubmitting] = useState(false);

  const onFinish = async (values: any) => {
    try {
      setSubmitting(true);
      const employeeData: AddEmployeeRequest = {
        username: values.username,
        password: values.password,
        confirmPassword: values.confirmPassword,
        fullName: values.fullName,
        email: values.email,
        phone: values.phone,
        address: values.address,
        identityCard: values.identityCard,
        dateOfBirth: dayjs(values.dateOfBirth).format("YYYY-MM-DD"),
        gender: values.gender,
      };
      await fetchCreateEmployee(employeeData);
      form.resetFields();
      toast.success("Employee added successfully!");
      onSuccess?.();
    } catch (error) {
      toast.error("Failed to add employee.");
    } finally {
      setSubmitting(false);
    }
  };

  useEffect(() => {
    if (!visible) form.resetFields();
  }, [visible]);

  return (
    <Modal
      title="Add New Employee"
      visible={visible}
      onCancel={onCancel}
      footer={null}
      width={800}
      destroyOnClose
    >
      <Form
        form={form}
        layout="vertical"
        onFinish={onFinish}
        initialValues={{ gender: "MALE" }}
      >
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item
              name="username"
              label="Username"
              rules={[
                { required: true, message: "Please enter a username" },
                { min: 3, message: "Minimum 3 characters" },
              ]}
            >
              <Input placeholder="Enter username" />
            </Form.Item>
            <Form.Item
              name="password"
              label="Password"
              rules={[
                { required: true, message: "Please enter a password" },
                { min: 6, message: "Minimum 6 characters" },
              ]}
            >
              <Input.Password placeholder="Enter password" />
            </Form.Item>
            <Form.Item
              name="confirmPassword"
              label="Confirm Password"
              dependencies={["password"]}
              rules={[
                { required: true, message: "Please confirm password" },
                ({ getFieldValue }) => ({
                  validator(_, value) {
                    if (!value || getFieldValue("password") === value) {
                      return Promise.resolve();
                    }
                    return Promise.reject(new Error("Passwords do not match"));
                  },
                }),
              ]}
            >
              <Input.Password placeholder="Confirm password" />
            </Form.Item>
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
                { type: "email", message: "Invalid email" },
              ]}
            >
              <Input placeholder="Enter email" />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item
              name="phone"
              label="Phone Number"
              rules={[
                { required: true, message: "Please enter phone number" },
                { pattern: /^[0-9+]+$/, message: "Digits and + only" },
                { min: 9, message: "Minimum 9 characters" },
              ]}
            >
              <Input placeholder="Enter phone number" />
            </Form.Item>
            <Form.Item
              name="identityCard"
              label="Identity Card"
              rules={[
                { required: true, message: "Please enter identity card" },
              ]}
            >
              <Input placeholder="Enter identity card" />
            </Form.Item>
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
          </Col>
        </Row>
        <Form.Item style={{ textAlign: "right" }}>
          <Button onClick={onCancel} style={{ marginRight: 8 }}>
            Cancel
          </Button>
          <Button
            type="primary"
            htmlType="submit"
            loading={isLoading || submitting}
          >
            Add Employee
          </Button>
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default AddEmployeeModal;
