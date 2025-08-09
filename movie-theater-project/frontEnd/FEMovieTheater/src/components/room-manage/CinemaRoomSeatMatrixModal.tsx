import React, { useEffect } from "react";
import { Modal, Spin } from "antd";
// import CinemaRoomSeatMatrix from "./CinemaRoomSeatMatrix";
import { useCinemaRoomCRUD } from "../../hooks/index";

interface Props {
  visible: boolean;
  roomId: string | null;
  onClose: () => void;
}

const CinemaRoomSeatMatrixModal: React.FC<Props> = ({
  visible,
  roomId,
  onClose,
}) => {
  const { fetchCinemaRoomDetail, cinemaRoomDetail, isLoading } =
    useCinemaRoomCRUD();

  useEffect(() => {
    if (visible && roomId) fetchCinemaRoomDetail(roomId);
  }, [visible, roomId]);

  return (
    <Modal
      visible={visible}
      title="Seat Matrix"
      onCancel={onClose}
      footer={null}
      width={800}
    >
      {isLoading || !cinemaRoomDetail ? (
        <div style={{ textAlign: "center", padding: 50 }}>
          <Spin size="large" />
        </div>
      ) : (
        // <CinemaRoomSeatMatrix
        //   rows={Number(cinemaRoomDetail.seatHang)}
        //   cols={Number(cinemaRoomDetail.seatCot)}
        // />
        <></>
      )}
    </Modal>
  );
};

export default CinemaRoomSeatMatrixModal;
