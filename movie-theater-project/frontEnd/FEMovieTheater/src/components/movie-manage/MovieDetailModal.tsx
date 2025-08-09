import React from "react";
import { Modal, Descriptions, Typography, Tag, Image } from "antd";
import { MovieDetailResponse } from "../../interfaces/index";
import { formatDuration } from "../../utils/index";

const detailModal: React.FC<{
  visible: boolean;
  detail: MovieDetailResponse | null;
  loading: boolean;
  onClose: () => void;
}> = ({ visible, detail, onClose }) => (
  <Modal
    visible={visible}
    title="Movie Details"
    onCancel={onClose}
    footer={null}
    width={800}
  >
    {detail && (
      <>
        <div style={{ display: "flex", gap: "20px", marginBottom: "20px" }}>
          <Image
            width={200}
            src={detail.posterUrl}
            alt="MovieList poster"
            style={{ borderRadius: 8 }}
          />
          <div style={{ flex: 1 }}>
            <Typography.Title level={3} style={{ margin: "0 0 10px 0" }}>
              {detail.title}
            </Typography.Title>
            <div style={{ marginBottom: "10px" }}>
              {detail.genres?.map((genre, index) => (
                <Tag key={index} color="blue" style={{ marginBottom: "5px" }}>
                  {genre}
                </Tag>
              ))}
            </div>
            <Typography.Text strong>Rating: </Typography.Text>
            <Typography.Text>{detail.rating || "N/A"}</Typography.Text>
            <br />
            <Typography.Text strong>Age Rating: </Typography.Text>
            <Typography.Text>{detail.ageRating}</Typography.Text>
          </div>
        </div>

        <Descriptions bordered column={2} size="small">
          <Descriptions.Item label="Release Date" span={1}>
            {new Date(detail.releaseDate).toLocaleDateString()}
          </Descriptions.Item>
          <Descriptions.Item label="Duration" span={1}>
            {formatDuration(detail.runningTime)}
          </Descriptions.Item>
          <Descriptions.Item label="Production Company" span={1}>
            {detail.productionCompany}
          </Descriptions.Item>
          <Descriptions.Item label="Version" span={1}>
            {detail.version}
          </Descriptions.Item>
          <Descriptions.Item label="Director" span={2}>
            {detail.director}
          </Descriptions.Item>
          <Descriptions.Item label="Actors" span={2}>
            {detail.actors.join(", ")}
          </Descriptions.Item>
          <Descriptions.Item label="Description" span={2}>
            {detail.description}
          </Descriptions.Item>
          {detail.trailerUrl && (
            <Descriptions.Item label="Trailer" span={2}>
              <a
                href={detail.trailerUrl}
                target="_blank"
                rel="noopener noreferrer"
              >
                Watch Trailer
              </a>
            </Descriptions.Item>
          )}
        </Descriptions>
      </>
    )}
  </Modal>
);

export default detailModal;
