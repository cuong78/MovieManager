import React, { useEffect, useState } from "react";
import {
  Modal,
  Form,
  Input,
  DatePicker,
  Select,
  InputNumber,
  Button,
  Spin,
  Col,
  Row,
  Image,
} from "antd";
import dayjs from "dayjs";
import { useMovieCRUD } from "../../hooks/index";

const { TextArea } = Input;
const { Option } = Select;

const genreOptions = [
  "Action",
  "Adventure",
  "Comedy",
  "Drama",
  "Fantasy",
  "Horror",
  "Mystery",
  "Romance",
  "Sci-Fi",
  "Thriller",
  "Animation",
  "Documentary",
  "Crime",
  "Family",
  "Musical",
  "War",
  "Western",
  "Biography",
];

const ageRatingOptions = [
  "G",
  "PG",
  "PG-13",
  "R",
  "NC-17",
  "T13",
  "T16",
  "T18",
  "K",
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

const UpdateMovieModal: React.FC<{
  visible: boolean;
  movieId: string | null;
  onClose: () => void;
}> = ({ visible, movieId, onClose }) => {
  const [form] = Form.useForm();
  const { fetchMovieDetail, movieDetail, fetchUpdateMovies, isLoading } =
    useMovieCRUD();
  const [loadingDetail, setLoadingDetail] = useState(false);
  const [imageUrl, setImageUrl] = useState<string>("");

  const handleImageChange = (value: string) => {
    setImageUrl(value);
    form.setFieldValue("posterUrl", value);
  };

  useEffect(() => {
    if (visible && movieId) {
      setLoadingDetail(true);
      fetchMovieDetail(movieId).finally(() => setLoadingDetail(false));
    }
  }, [visible, movieId]);

  useEffect(() => {
    if (movieDetail)
      form.setFieldsValue({
        ...movieDetail,
        releaseDate: dayjs(movieDetail.releaseDate),
        runningTime: parseInt(movieDetail.runningTime),
        purchaseDate: dayjs(movieDetail.purchaseDate),
      });
  }, [movieDetail]);

  const onFinish = async (values: any) => {
    await fetchUpdateMovies(movieId!, {
      ...values,
      releaseDate: values.releaseDate.format("YYYY-MM-DD"),
      runningTime: values.runningTime.toString(),
      purchaseDate: values.purchaseDate.format("YYYY-MM-DD"),
    });
    onClose();
  };

  return (
    <Modal
      visible={visible}
      title="Update Movie"
      footer={null}
      width={800}
      onCancel={onClose}
      destroyOnClose
    >
      {loadingDetail ? (
        <Spin />
      ) : (
        <Form
          form={form}
          layout="vertical"
          onFinish={onFinish}
          initialValues={{
            genres: [],
            ageRating: "PG",
            rating: "",
          }}
        >
          <Row gutter={24}>
            {/* Left Column - MovieList Information */}
            <Col xs={24} md={16}>
              <Row gutter={16}>
                <Col xs={24} sm={12}>
                  <Form.Item
                    label="MovieList Title"
                    name="title"
                    rules={[
                      { required: true, message: "Please enter movie title" },
                    ]}
                  >
                    <Input placeholder="Enter movie title" />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12}>
                  <Form.Item
                    label="Release Date"
                    name="releaseDate"
                    rules={[
                      { required: true, message: "Please select release date" },
                    ]}
                  >
                    <DatePicker style={{ width: "100%" }} />
                  </Form.Item>
                </Col>
              </Row>

              <Row gutter={16}>
                <Col xs={24} sm={12}>
                  <Form.Item
                    label="Production Company"
                    name="productionCompany"
                    rules={[
                      {
                        required: true,
                        message: "Please enter production company",
                      },
                    ]}
                  >
                    <Input placeholder="Enter production company" />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12}>
                  <Form.Item
                    label="Running Time (minutes)"
                    name="runningTime"
                    rules={[
                      { required: true, message: "Please enter running time" },
                    ]}
                  >
                    <InputNumber
                      min={1}
                      max={1000}
                      style={{ width: "100%" }}
                      placeholder="Enter running time in minutes"
                    />
                  </Form.Item>
                </Col>
              </Row>

              <Row gutter={16}>
                <Col xs={24} sm={8}>
                  <Form.Item
                    label="Version"
                    name="version"
                    rules={[
                      { required: true, message: "Please enter version" },
                    ]}
                  >
                    <Input placeholder="e.g., 1.0" />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={8}>
                  <Form.Item
                    label="Age Rating"
                    name="ageRating"
                    rules={[
                      { required: true, message: "Please select age rating" },
                    ]}
                  >
                    <Select placeholder="Select age rating">
                      {ageRatingOptions.map((rating) => (
                        <Option key={rating} value={rating}>
                          {rating}
                        </Option>
                      ))}
                    </Select>
                  </Form.Item>
                </Col>
                <Col xs={24} sm={8}>
                  <Form.Item label="Rating" name="rating">
                    <Input placeholder="e.g., 8.5/10" />
                  </Form.Item>
                </Col>
              </Row>

              <Form.Item
                label="Director"
                name="director"
                rules={[
                  { required: true, message: "Please enter director name" },
                ]}
              >
                <Input placeholder="Enter director name" />
              </Form.Item>

              <Form.Item
                label="Actors"
                name="actors"
                rules={[{ required: true, message: "Please enter actors" }]}
              >
                <Select mode="multiple" placeholder="Select actors" allowClear>
                  {actors.map((actor) => (
                    <Option key={actor.id} value={actor.name}>
                      {actor.name}
                    </Option>
                  ))}
                </Select>
              </Form.Item>

              <Form.Item
                label="Genres"
                name="genres"
                rules={[
                  {
                    required: true,
                    message: "Please select at least one genre",
                  },
                ]}
              >
                <Select mode="multiple" placeholder="Select genres" allowClear>
                  {genreOptions.map((genre) => (
                    <Option key={genre} value={genre}>
                      {genre}
                    </Option>
                  ))}
                </Select>
              </Form.Item>

              <Form.Item label="Trailer URL" name="trailerUrl">
                <Input placeholder="Enter trailer URL (optional)" />
              </Form.Item>

              <Form.Item
                label="Description"
                name="description"
                rules={[
                  { required: true, message: "Please enter movie description" },
                ]}
              >
                <TextArea rows={4} placeholder="Enter movie description" />
              </Form.Item>

              <Row gutter={16}>
                <Col xs={24} sm={12}>
                  <Form.Item
                    label="Purchase Price"
                    name="purchasePrice"
                    rules={[
                      {
                        required: true,
                        message: "Please enter purchase price",
                      },
                    ]}
                  >
                    <InputNumber
                      min={0}
                      style={{ width: "100%" }}
                      placeholder="Enter purchase price"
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
                </Col>
                <Col xs={24} sm={12}>
                  <Form.Item
                    label="Purchase Date"
                    name="purchaseDate"
                    rules={[
                      {
                        required: true,
                        message: "Please select purchase date",
                      },
                    ]}
                  >
                    <DatePicker style={{ width: "100%" }} format="YYYY-MM-DD" />
                  </Form.Item>
                </Col>
              </Row>
            </Col>

            {/* Right Column - Poster */}
            <Col xs={24} md={8}>
              <Form.Item
                label="Poster URL"
                name="posterUrl"
                rules={[{ required: true, message: "Please enter poster URL" }]}
              >
                <Input
                  placeholder="Enter poster image URL"
                  onChange={(e) => handleImageChange(e.target.value)}
                />
              </Form.Item>

              {imageUrl && (
                <div style={{ textAlign: "center", marginTop: "16px" }}>
                  <Image
                    width={200}
                    src={imageUrl}
                    alt="MovieList Poster Preview"
                    style={{ borderRadius: "8px" }}
                    fallback="data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAMIAAADDCAYAAADQvc6UAAABRWlDQ1BJQ0MgUHJvZmlsZQAAKJFjYGASSSwoyGFhYGDIzSspCnJ3UoiIjFJgf8LAwSDCIMogwMCcmFxc4BgQ4ANUwgCjUcG3awyMIPqyLsis7PPOq3QdDFcvjV3jOD1boQVTPQrgSkktTgbSf4A4LbmgqISBgTEFyFYuLykAsTuAbJEioKOA7DkgdjqEvQHEToKwj4DVhAQ5A9k3gGyB5IxEoBmML4BsnSQk8XQkNtReEOBxcfXxUQg1Mjc0dyHgXNJBSWpFCYh2zi+oLMpMzyhRcASGUqqCZ16yno6CkYGRAQMDKMwhqj/fAIcloxgHQqxAjIHBEugw5sUIsSQpBobtQPdLciLEVJYzMPBHMDBsayhILEqEO4DxG0txmrERhM29nYGBddr//5/DGRjYNRkY/l7////39v///y4Dmn+LgeHANwDrkl1AuO+pmgAAADhlWElmTU0AKgAAAAgAAYdpAAQAAAABAAAAGgAAAAAAAqACAAQAAAABAAAAwqADAAQAAAABAAAAwwAAAAD9b/HnAAAHlklEQVR4Ae3dP3Ik1RnG4W+FgYxN"
                  />
                  <div style={{ marginTop: "8px", color: "#666" }}>
                    Poster Preview
                  </div>
                </div>
              )}
            </Col>
          </Row>

          <div style={{ textAlign: "center", marginTop: "32px" }}>
            <Button
              type="default"
              onClick={onClose}
              style={{ marginRight: "16px" }}
            >
              Cancel
            </Button>
            <Button
              type="primary"
              htmlType="submit"
              loading={isLoading}
              size="large"
            >
              {isLoading ? "Updating..." : "Update MovieList"}
            </Button>
          </div>
        </Form>
      )}
    </Modal>
  );
};

export default UpdateMovieModal;
