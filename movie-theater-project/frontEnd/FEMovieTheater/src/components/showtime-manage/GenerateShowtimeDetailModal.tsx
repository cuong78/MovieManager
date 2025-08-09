import React, { useState, useEffect } from "react";
import {
  Button,
  DatePicker,
  InputNumber,
  message,
  Form,
  Space,
  Select,
} from "antd";
import { useShowtimeGenerator } from "../../hooks/index";
import { useMovieList } from "../../hooks/index";
import { Dayjs } from "dayjs";
import dayjs from "dayjs";
import isSameOrBefore from "dayjs/plugin/isSameOrBefore";
import { toast } from "react-toastify";

dayjs.extend(isSameOrBefore);

const { RangePicker } = DatePicker;

interface GenerateShowtimeDetailModalProps {
  onClose: () => void;
  onSuccess: () => void;
}

const GenerateShowtimeDetailModal: React.FC<
  GenerateShowtimeDetailModalProps
> = ({ onClose, onSuccess }) => {
  const [form] = Form.useForm();
  const { isLoading, generateShowtime } = useShowtimeGenerator();
  const { movies, fetchAllMovies } = useMovieList();
  const [dateRange, setDateRange] = useState<[Dayjs, Dayjs] | null>(null);
  const [selectedMovies, setSelectedMovies] = useState<string[]>([]);

  useEffect(() => {
    fetchAllMovies(0);
  }, []);

  // Hàm tạo danh sách tất cả các ngày trong khoảng thời gian
  const generateDateRange = (startDate: Dayjs, endDate: Dayjs): Dayjs[] => {
    const dates: Dayjs[] = [];
    let currentDate = startDate.clone();

    while (currentDate.isSameOrBefore(endDate, "day")) {
      dates.push(currentDate.clone());
      currentDate = currentDate.add(1, "day");
    }

    return dates;
  };

  const handleFinish = async (values: any) => {
    if (!dateRange) {
      toast.error("Vui lòng chọn khoảng thời gian!");
      return;
    }

    try {
      // Tạo danh sách tất cả các ngày trong khoảng thời gian
      const allDates = generateDateRange(dateRange[0], dateRange[1]);

      const payload = {
        movieIds: selectedMovies.map((id) => Number(id)),
        dates: allDates.map((d) => d.format("YYYY-MM-DD")),
        basePrice: values.basePrice || null,
      };

      console.log(
        "Generated dates:",
        allDates.map((d) => d.format("YYYY-MM-DD"))
      );

      await generateShowtime(payload);
      message.success("Tạo lịch chiếu tự động thành công!");
      form.resetFields();
      setSelectedMovies([]);
      setDateRange(null);
      onSuccess();
      onClose();
    } catch (err) {
      message.error("Tạo lịch chiếu tự động thất bại!");
    }
  };

  const movieOptions =
    movies?.map((movie) => ({
      label: movie.title,
      value: movie.movieId,
    })) || [];

  return (
    <div style={{ padding: 24 }}>
      <h2>Tạo lịch chiếu tự động</h2>
      <Form form={form} layout="vertical" onFinish={handleFinish}>
        <Form.Item
          label="Chọn phim"
          name="movieIds"
          rules={[{ required: true, message: "Chọn ít nhất 1 phim!" }]}
        >
          <Select
            mode="multiple"
            placeholder="Chọn các phim muốn tạo lịch chiếu"
            options={movieOptions}
            value={selectedMovies}
            onChange={setSelectedMovies}
            style={{ width: "100%" }}
          />
        </Form.Item>
        <Form.Item
          label="Chọn khoảng thời gian chiếu"
          required
          rules={[
            { required: true, message: "Vui lòng chọn khoảng thời gian!" },
          ]}
        >
          <RangePicker
            value={dateRange as any}
            onChange={(vals) => setDateRange((vals as [Dayjs, Dayjs]) || null)}
            style={{ width: "100%" }}
            format="DD/MM/YYYY"
            placeholder={["Từ ngày", "Đến ngày"]}
          />
        </Form.Item>
        <Form.Item label="Giá vé cơ bản (có thể để trống)" name="basePrice">
          <InputNumber
            min={1}
            style={{ width: "100%" }}
            placeholder="Nhập giá vé hoặc để trống"
          />
        </Form.Item>
        <Form.Item>
          <Space>
            <Button type="primary" htmlType="submit" loading={isLoading}>
              Tạo lịch chiếu
            </Button>
            <Button
              htmlType="button"
              onClick={() => {
                form.resetFields();
                setSelectedMovies([]);
                setDateRange(null);
              }}
            >
              Làm mới
            </Button>
            <Button onClick={onClose}>Hủy</Button>
          </Space>
        </Form.Item>
      </Form>
    </div>
  );
};

export default GenerateShowtimeDetailModal;
