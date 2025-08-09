import React, { useState, useEffect } from "react";
import { Form, Button, Select, message, Card, Typography, Space } from "antd";
import { useShowtimeCRUD } from "../../hooks/modules/useShowtime.ts";
import { useCinemaRoomList } from "../../hooks/modules/useCinemaRoom.ts";
import { useMovieList } from "../../hooks/modules/useMovie.ts";
import { CreateShowtimeRequest } from "../../interfaces/modules/showtime.ts";

const { Title } = Typography;
const { Option } = Select;

interface AddShowtimeProps {
  onClose: () => void;
}

const AddShowtime: React.FC<AddShowtimeProps> = ({ onClose }) => {
  const [form] = Form.useForm();
  const { createShowtime, isLoading: isLoadingShowtime } = useShowtimeCRUD();
  const {
    fetchAllCinemaRooms,
    cinemaRooms,
    isLoading: loadingCinemaRooms,
  } = useCinemaRoomList();
  const { fetchAllMovies, movies, isLoading: loadingMovies } = useMovieList();
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    const loadData = async () => {
      await fetchAllCinemaRooms();
      await fetchAllMovies(0);
    };
    loadData();
  }, []);

  useEffect(() => {
    // console.log('Cinema Rooms:', cinemaRooms);
  }, [cinemaRooms]);

  const onFinish = async (values: any) => {
    try {
      setSubmitting(true);
      // console.log('Form values:', values);

      // Create a showtime with movieId and cinemaRoomId
      const showtimeData: CreateShowtimeRequest = {
        movieId: values.movieId,
        cinemaRoomId: values.cinemaRoomId,
      };

      // console.log('Showtime data:', showtimeData);
      const createdShowtime = await createShowtime(showtimeData);

      if (!createdShowtime) {
        throw new Error("Failed to create showtime");
      }

      form.resetFields();
      message.success(
        "Showtime added successfully! You can now add details in edit mode."
      );
      onClose();
    } catch (error) {
      console.error("Error:", error);
      message.error("An error occurred while adding the showtime");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div style={{ padding: "24px" }}>
      <div style={{ marginBottom: "24px" }}>
        <Title level={2}>Add New Showtime</Title>
      </div>

      <Card>
        <Form
          form={form}
          layout="vertical"
          onFinish={onFinish}
          initialValues={{ movieId: undefined, cinemaRoomId: undefined }}
        >
          <Form.Item
            name="movieId"
            label="MovieList"
            rules={[{ required: true, message: "Please select a movie" }]}
          >
            <Select
              placeholder="Select movie"
              loading={loadingMovies}
              optionFilterProp="children"
            >
              {movies &&
                movies?.map((movie) => (
                  <Option key={`movie-${movie.movieId}`} value={movie.movieId}>
                    {movie.title}
                  </Option>
                ))}
            </Select>
          </Form.Item>

          <Form.Item
            name="cinemaRoomId"
            label="Cinema Room"
            rules={[{ required: true, message: "Please select a cinema room" }]}
          >
            <Select
              placeholder="Select cinema room"
              loading={loadingCinemaRooms}
              optionFilterProp="children"
              showSearch
            >
              {cinemaRooms?.map((room) => (
                <Option key={`room-${room.id}`} value={room.id}>
                  {room.roomName} ({room.screenType})
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item>
            <Space>
              <Button
                type="primary"
                htmlType="submit"
                loading={isLoadingShowtime || submitting}
              >
                Create Showtime
              </Button>
              <Button htmlType="button" onClick={() => form.resetFields()}>
                Reset
              </Button>
              <Button onClick={onClose}>Cancel</Button>
            </Space>
          </Form.Item>
        </Form>
      </Card>
    </div>
  );
};

export default AddShowtime;
