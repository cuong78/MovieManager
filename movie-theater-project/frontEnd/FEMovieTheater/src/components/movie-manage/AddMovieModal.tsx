import React, { useState } from "react";
import {
  Modal,
  Form,
  Input,
  DatePicker,
  Select,
  InputNumber,
  Button,
  message,
  Row,
  Col,
} from "antd";
import dayjs from "dayjs";
import { useMovieCRUD } from "../../hooks/index";

const { TextArea } = Input;

const ageRatingOptions = [
  { value: "G", label: "G - Mọi lứa tuổi" },
  { value: "PG", label: "PG - Phụ huynh hướng dẫn" },
  { value: "PG-13", label: "PG-13 - Trên 13 tuổi" },
  { value: "R", label: "R - Hạn chế" },
  { value: "NC-17", label: "NC-17 - Trên 17 tuổi" },
];

const versionOptions = [
  { value: "2D", label: "2D" },
  { value: "3D", label: "3D" },
  { value: "IMAX", label: "IMAX" },
  { value: "4DX", label: "4DX" },
];

const genreOptions = [
  { value: "Hành động", label: "Hành động" },
  { value: "Phiêu lưu", label: "Phiêu lưu" },
  { value: "Hài", label: "Hài" },
  { value: "Kinh dị", label: "Kinh dị" },
  { value: "Lãng mạn", label: "Lãng mạn" },
  { value: "Khoa học viễn tưởng", label: "Khoa học viễn tưởng" },
  { value: "Tài liệu", label: "Tài liệu" },
  { value: "Hoạt hình", label: "Hoạt hình" },
];

const actors = [
  { id: 1, name: "Tom Hanks" },
  { id: 2, name: "Meryl Streep" },
  { id: 3, name: "Leonardo DiCaprio" },
  { id: 4, name: "Scarlett Johansson" },
  { id: 5, name: "Robert Downey Jr." },
  { id: 6, name: "Jennifer Lawrence" },
  { id: 7, name: "Brad Pitt" },
  { id: 8, name: "Angelina Jolie" },
  { id: 9, name: "Denzel Washington" },
  { id: 10, name: "Emma Stone" },
  { id: 11, name: "Johnny Depp" },
  { id: 12, name: "Natalie Portman" },
  { id: 13, name: "Chris Hemsworth" },
  { id: 14, name: "Charlize Theron" },
  { id: 15, name: "Will Smith" },
  { id: 16, name: "Cate Blanchett" },
  { id: 17, name: "Matt Damon" },
  { id: 18, name: "Anne Hathaway" },
  { id: 19, name: "Ryan Gosling" },
  { id: 20, name: "Emma Watson" },
];

const AddMovieModal: React.FC<{ visible: boolean; onClose: () => void }> = ({
  visible,
  onClose,
}) => {
  const [form] = Form.useForm();
  const { fetchCreateMovies, isLoading } = useMovieCRUD();
  const [uploading, setUploading] = useState(false);

  const onFinish = async (values: any) => {
    setUploading(true);
    await fetchCreateMovies({
      ...values,
      posterUrl: "image",
      releaseDate: dayjs(values.releaseDate).format("YYYY-MM-DD"),
      runningTime: values.runningTime.toString(),
      purchaseDate: dayjs(values.purchaseDate).format("YYYY-MM-DD"),
    });
    message.success("Tạo phim mới thành công!");
    form.resetFields();
    onClose();
    setUploading(false);
  };

  return (
    <Modal
      visible={visible}
      title="Add Movie"
      footer={null}
      width={800}
      onCancel={onClose}
      destroyOnClose
    >
      <Form
        form={form}
        layout="vertical"
        onFinish={onFinish}
        initialValues={{
          version: "2D",
          ageRating: "G",
          actors: [] as string[],
        }}
      >
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item
              name="title"
              label="Title"
              rules={[{ required: true, message: "Vui lòng nhập tên phim" }]}
            >
              <Input placeholder="Nhập tên phim" />
            </Form.Item>

            <Form.Item
              name="releaseDate"
              label="Release Date"
              rules={[
                { required: true, message: "Vui lòng chọn ngày phát hành" },
              ]}
            >
              <DatePicker style={{ width: "100%" }} format="DD/MM/YYYY" />
            </Form.Item>

            <Form.Item
              name="director"
              label="Đạo diễn"
              rules={[
                { required: true, message: "Vui lòng nhập tên đạo diễn" },
              ]}
            >
              <Input placeholder="Nhập tên đạo diễn" />
            </Form.Item>

            <Form.Item
              name="actors"
              label="Diễn viên"
              rules={[
                {
                  required: true,
                  message: "Vui lòng chọn ít nhất một diễn viên",
                },
              ]}
            >
              <Select
                mode="multiple"
                placeholder="Chọn diễn viên"
                options={actors.map((a) => ({ value: a.name, label: a.name }))}
              />
            </Form.Item>

            <Form.Item
              name="productionCompany"
              label="Hãng sản xuất"
              rules={[
                { required: true, message: "Vui lòng nhập hãng sản xuất" },
              ]}
            >
              <Input placeholder="Nhập hãng sản xuất" />
            </Form.Item>

            <Form.Item
              name="purchasePrice"
              label="Giá mua phim (VNĐ)"
              rules={[
                { required: true, message: "Vui lòng nhập giá mua phim" },
              ]}
            >
              <InputNumber
                min={0}
                style={{ width: "100%" }}
                placeholder="Nhập giá mua phim"
                formatter={(value: string | number | undefined) =>
                  typeof value === "number"
                    ? value.toLocaleString("vi-VN")
                    : value
                    ? value.replace(/\B(?=(\d{3})+(?!\d))/g, ",")
                    : ""
                }
                parser={(value: string | undefined) =>
                  value ? value.replace(/\$\s?|(,*)/g, "") : ""
                }
              />
            </Form.Item>

            <Form.Item
              name="purchaseDate"
              label="Ngày mua phim"
              rules={[
                { required: true, message: "Vui lòng chọn ngày mua phim" },
              ]}
            >
              <DatePicker style={{ width: "100%" }} format="YYYY-MM-DD" />
            </Form.Item>
          </Col>

          <Col span={12}>
            <Form.Item
              name="runningTime"
              label="Thời lượng (phút)"
              rules={[
                { required: true, message: "Vui lòng nhập thời lượng phim" },
              ]}
            >
              <InputNumber
                min={1}
                max={300}
                style={{ width: "100%" }}
                placeholder="Nhập thời lượng phút"
              />
            </Form.Item>

            <Form.Item
              name="version"
              label="Phiên bản"
              rules={[{ required: true, message: "Vui lòng chọn phiên bản" }]}
            >
              <Select options={versionOptions} />
            </Form.Item>

            <Form.Item
              name="ageRating"
              label="Độ tuổi"
              rules={[{ required: true, message: "Vui lòng chọn độ tuổi" }]}
            >
              <Select options={ageRatingOptions} />
            </Form.Item>

            <Form.Item name="genres" label="Thể loại">
              <Select
                mode="multiple"
                options={genreOptions}
                placeholder="Chọn thể loại phim"
              />
            </Form.Item>

            <Form.Item
              name="trailerUrl"
              label="Link trailer"
              rules={[{ type: "url", message: "Vui lòng nhập URL hợp lệ" }]}
            >
              <Input placeholder="Nhập URL trailer" />
            </Form.Item>

            <Form.Item
              name="rating"
              label="Rating"
              // rules={[{type: 'number', message: 'Vui lòng nhập rating hợp lệ'}]}
            >
              <Input placeholder="Nhập rating" />
            </Form.Item>
          </Col>
        </Row>

        <Form.Item name="description" label="Mô tả phim">
          <TextArea rows={4} placeholder="Nhập mô tả phim" />
        </Form.Item>

        <Form.Item>
          <Button
            type="primary"
            htmlType="submit"
            loading={isLoading || uploading}
            style={{ marginRight: 16 }}
          >
            Tạo phim
          </Button>
          <Button htmlType="button" onClick={() => form.resetFields()}>
            Đặt lại
          </Button>
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default AddMovieModal;
