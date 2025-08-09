import React, { useEffect, useState } from "react";
import { Tabs } from "antd";
import dayjs from "dayjs";

import ShowtimeTab from "./ShowtimeTab";
import ShowtimeDetailTab from "./ShowtimeDetailTab";
import CalendarTab from "./CalendarTab";

import {
  useShowtimeList,
  useShowtimeCRUD,
  useShowtimeDetailList,
  useShowtimeDetail,
} from "../../hooks/index";

import { OpenPopup } from "../common/Popup";
import AddShowtime from "./AddShowtime";
import AddShowtimeDetail from "./AddShowtimeDetail";
import EditShowtimeDetail from "./EditShowtimeDetail";
import GenerateShowtimeDetailModal from "./GenerateShowtimeDetailModal";
import {apiDeleteShowtimeDetail} from "../../apis";

const UnifiedShowtimeManagement: React.FC = () => {
  // --- showtimes ---
  const { showTimes, fetchAllShowTimes, isLoading: loadST } = useShowtimeList();
  const { deleteShowtime } = useShowtimeCRUD();
  const [stFilter, setStFilter] = useState("");
  const [filteredShowtimes, setFilteredShowtimes] = useState(showTimes);
  const [addSTVis, setAddSTVis] = useState(false);

  // --- details ---
  const {
    showtimeDetails,
    fetchAllShowtimeDetails,
    isLoading: loadSTD,
  } = useShowtimeDetailList();
  const detailActions = useShowtimeDetail();
  const [filters, setFilters] = useState({
    detailKw: "",
    movieId: "",
    roomId: "",
    date: "" as string | null,
  });
  const [addSTDVis, setAddSTDVis] = useState(false);
  const [editSTDVis, setEditSTDVis] = useState(false);
  const [selSTDId, setSelSTDId] = useState<string | null>(null);

  // --- calendar ---
  const [calDate, setCalDate] = useState(dayjs().format("YYYY-MM-DD"));
  const [calShowtimes, setCalShowtimes] = useState(showtimeDetails);

  // --- generate modal ---
  const [genVis, setGenVis] = useState(false);

  // --- tabs ---
  const [tab, setTab] = useState<"showtime" | "detail" | "calendar">(
    "showtime"
  );

  // initial load
  useEffect(() => {
    fetchAllShowTimes();
    fetchAllShowtimeDetails();
  }, []);

  // filter showtimes
  useEffect(() => {
    setFilteredShowtimes(
      stFilter
        ? showTimes.filter((s) =>
            [s.movieTitle, s.cinemaRoomName]
              .join(" ")
              .toLowerCase()
              .includes(stFilter.toLowerCase())
          )
        : showTimes
    );
  }, [stFilter, showTimes]);

  // filter details
  const [filteredDetails, setFilteredDetails] = useState(showtimeDetails);
  useEffect(() => {
    let arr = showtimeDetails;
    if (filters.detailKw) {
      const kw = filters.detailKw.toLowerCase();
      arr = arr.filter(
        (d) =>
          d.movieTitle.toLowerCase().includes(kw) ||
          d.roomName.toLowerCase().includes(kw) ||
          dayjs(d.startTime).format("YYYY-MM-DD").includes(kw)
      );
    }
    if (filters.movieId) {
      arr = arr.filter((d) => String(d.movieId) === filters.movieId);
    }
    if (filters.roomId) {
      arr = arr.filter((d) => String((d as any).roomId) === filters.roomId);
    }
    if (filters.date) {
      arr = arr.filter(
        (d) => dayjs(d.startTime).format("YYYY-MM-DD") === filters.date
      );
    }
    setFilteredDetails(arr);
  }, [filters, showtimeDetails]);

  // calendar data
  useEffect(() => {
    setCalShowtimes(
      showtimeDetails.filter(
        (d) => dayjs(d.startTime).format("YYYY-MM-DD") === calDate
      )
    );
  }, [calDate, showtimeDetails]);

  // reload details
  const reloadSTD = () => {
    fetchAllShowtimeDetails();
  };

    const handleDelete = (id: string) => {
        apiDeleteShowtimeDetail(id);
    };

  return (
    <>
      <Tabs
        activeKey={tab}
        onChange={(key) => setTab(key as typeof tab)}
        type="card"
      >
        <Tabs.TabPane key="showtime" tab="Showtimes">
          <ShowtimeTab
            data={filteredShowtimes}
            loading={loadST}
            onSearch={setStFilter}
            onDelete={(id) => {
              deleteShowtime(id.toString());
              fetchAllShowTimes();
            }}
            onAdd={() => setAddSTVis(true)}
          />
        </Tabs.TabPane>

        <Tabs.TabPane key="detail" tab="Details">
          <ShowtimeDetailTab
            data={filteredDetails}
            loading={loadSTD}
            filters={filters}
            onFilterChange={(f, v) => setFilters((p) => ({ ...p, [f]: v }))}
            onFetchBy={(t) => {
              if (t === "movie")
                detailActions.fetchShowtimeDetailByMovieId(filters.movieId);
              if (t === "room")
                detailActions.fetchShowtimeDetailByRoomId(filters.roomId);
              if (t === "date")
                detailActions.fetchShowtimeDetailByDate(filters.date!);
              if (t === "roomDate")
                detailActions.fetchShowtimeDetailByRoomIdAndDate(
                  filters.roomId,
                  filters.date!
                );
            }}
            onAdd={() => setAddSTDVis(true)}
            onEdit={(id) => {
              setSelSTDId(id);
              setEditSTDVis(true);
            }}
            onDelete={(id: string) => {
                handleDelete(id);
              reloadSTD();
            }}
          />
        </Tabs.TabPane>

        <Tabs.TabPane key="calendar" tab="Calendar">
          <CalendarTab
            date={calDate}
            data={calShowtimes}
            loading={loadSTD}
            onDateSelect={setCalDate}
            onGenerate={() => setGenVis(true)}
            onEdit={(id) => {
              setSelSTDId(id);
              setEditSTDVis(true);
            }}
            onDelete={(id: string) => {
                handleDelete(id);
              reloadSTD();
            }}
          />
        </Tabs.TabPane>
      </Tabs>

      {/* Add Showtime */}
      <OpenPopup
        isVisible={addSTVis}
        handleClose={() => setAddSTVis(false)}
        isLoading={false}
        width={1000}
      >
        <AddShowtime onClose={() => setAddSTVis(false)} />
      </OpenPopup>

      {/* Add Detail */}
      <OpenPopup
        isVisible={addSTDVis}
        handleClose={() => setAddSTDVis(false)}
        isLoading={false}
        width={800}
      >
        <AddShowtimeDetail
          onClose={() => {
            setAddSTDVis(false);
            reloadSTD();
          }}
        />
      </OpenPopup>

      {/* Edit Detail */}
      <OpenPopup
        isVisible={editSTDVis}
        handleClose={() => setEditSTDVis(false)}
        isLoading={false}
        width={800}
      >
        <EditShowtimeDetail
          showtimeDetailId={selSTDId!}
          onClose={() => {
            setEditSTDVis(false);
            reloadSTD();
          }}
        />
      </OpenPopup>

      {/* Generate Modal */}
      <OpenPopup
        isVisible={genVis}
        handleClose={() => setGenVis(false)}
        isLoading={false}
        width={600}
      >
        <GenerateShowtimeDetailModal
          onClose={() => setGenVis(false)}
          onSuccess={() => {
            reloadSTD();
            setGenVis(false);
          }}
        />
      </OpenPopup>
    </>
  );
};

export default UnifiedShowtimeManagement;
