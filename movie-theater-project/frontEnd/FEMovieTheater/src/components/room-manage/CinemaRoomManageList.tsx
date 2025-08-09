import React, { useEffect, useState } from "react";
import CinemaRoomTable from "./CinemaRoomTable.tsx";
import AddCinemaRoomModal from "./AddCinemaRoomModal.tsx";
import UpdateCinemaRoomModal from "./UpdateCinemaRoomModal.tsx";
import CinemaRoomDetailModal from "./CinemaRoomDetailModal.tsx";
// import CinemaRoomSeatMatrixModal from "./CinemaRoomSeatMatrixModal.tsx";
import { useCinemaRoomList, useCinemaRoomCRUD } from "../../hooks/index";

const CinemaRoomManageContainer: React.FC = () => {
  const { fetchAllCinemaRooms, isLoading, cinemaRooms, totalPages } =
    useCinemaRoomList();
  const {
    fetchCinemaRoomDetail,
    cinemaRoomDetail,
    isLoading: loadingDetail,
  } = useCinemaRoomCRUD();

  const [search, setSearch] = useState("");
  const [page, setPage] = useState(1);
  const [detailVisible, setDetailVisible] = useState(false);
  // const [seatVisible, setSeatVisible] = useState(false);
  const [addVisible, setAddVisible] = useState(false);
  const [editVisible, setEditVisible] = useState(false);
  const [selectedId, setSelectedId] = useState<string | null>(null);

  useEffect(() => {
    fetchAllCinemaRooms();
  }, []);

  const handleViewDetail = async (id: string) => {
    setSelectedId(id);
    await fetchCinemaRoomDetail(id);
    setDetailVisible(true);
  };

  const handleEdit = (id: string) => {
    setSelectedId(id);
    setEditVisible(true);
  };

  // const handleSeat = (id: string) => {
  //   setSelectedId(id);
  //   setSeatVisible(true);
  // };

  return (
    <>
      <CinemaRoomTable
        data={cinemaRooms}
        loading={isLoading}
        page={page}
        totalPages={totalPages}
        onSearch={setSearch}
        onPageChange={setPage}
        onViewDetail={handleViewDetail}
        onAdd={() => setAddVisible(true)}
        onEdit={handleEdit}
        // onSeat={handleSeat}
      />

      <AddCinemaRoomModal
        visible={addVisible}
        onClose={() => {
          setAddVisible(false);
          fetchAllCinemaRooms();
        }}
      />

      <UpdateCinemaRoomModal
        visible={editVisible}
        roomId={selectedId}
        onClose={() => {
          setEditVisible(false);
          fetchAllCinemaRooms();
        }}
      />

      <CinemaRoomDetailModal
        visible={detailVisible}
        detail={cinemaRoomDetail}
        loading={loadingDetail}
        onClose={() => setDetailVisible(false)}
      />

      {/* <CinemaRoomSeatMatrixModal
        visible={seatVisible}
        roomId={selectedId}
        onClose={() => setSeatVisible(false)}
      /> */}
    </>
  );
};

export default CinemaRoomManageContainer;
