import React, {useCallback, useEffect, useMemo, useState} from "react";
import {useParams} from "react-router-dom";
import {useMovieShowtime} from "../../hooks/modules/useMovie.ts";
import {useShowtimeDetail, useShowtimeDetailCRUD} from "../../hooks/modules/useShowtimeDetail.ts";
import type {SeatResponse} from "../../interfaces/modules/seat.ts";
import AutoLayout from "../../layouts/Layout.tsx";
import {ConfigProvider} from "antd";
import styles from "./module-css/SeatAndFoodPage.module.css";
import ShortMovieInfo from "../../components/Movie/ShortMovieInfo.tsx";
import SeatGrid from "../../components/Seat/SeatGrid.tsx";
import {BookingSummary} from "../../components/Booking/BookingSummary.tsx";
import {SelectedFoodCombos, SelectedFoodItems} from "../../interfaces/modules/food.ts";
import {useFood} from "../../hooks/modules/useFood.ts";
import {useFoodCombo} from "../../hooks/modules/useFoodCombo.ts";
import FoodSelection from "../../components/Food/FoodSelection.tsx";

const SeatAndFoodPage: React.FC = () => {

    const { movieId, showtimeId } = useParams<{ movieId: string; showtimeId: string }>();

    const {movieDetail, fetchMovieDetail, isLoading: loadingMovie,} = useMovieShowtime();
    const {showtimeSeats, fetchSeatByShowtimeDetailId, isLoading: loadingSeats,} = useShowtimeDetail();
    const {showtimeDetail, fetchShowtimeDetailById, isLoading: loadingDetail,} = useShowtimeDetailCRUD();
    const {foods, fetchAllFoods} = useFood();
    const {combos, fetchAllCombo} = useFoodCombo();

    const [tabs, setTabs] = useState<'Seat' | 'Food'>('Seat');
    const [selectedSeats, setSelectedSeats] = useState<SeatResponse[]>([]);
    const [seats, setSeats] = useState<SeatResponse[]>([]);
    const [selectedFoodItems, setSelectedFoodItems] = useState<SelectedFoodItems[]>([]);
    const [selectedFoodCombos, setSelectedFoodCombos] = useState<SelectedFoodCombos[]>([]);


    useEffect(() => {
        if (movieId && showtimeId) {
            fetchMovieDetail(movieId).then();
            fetchSeatByShowtimeDetailId(showtimeId).then();
            fetchShowtimeDetailById(showtimeId).then();
            fetchAllFoods().then();
            fetchAllCombo().then();
        }
    }, [movieId, showtimeId]);

    useEffect(() => {
        if (showtimeSeats?.seats) {
            setSeats(showtimeSeats.seats);
        }
    }, [showtimeSeats?.seats]);


    // Handler: select or deselect a seat
    const handleSeatToggle = useCallback(
        (seat: SeatResponse) => {
            setSeats(prev =>
                prev.map(s =>
                    s.seatId === seat.seatId
                        ? { ...s, seatStatus: s.seatStatus === 'AVAILABLE' ? 'SELECTED' : 'AVAILABLE' }
                        : s

                )
            );
            // console.log("id: ", seat.seatId, " | status: ", seat.seatStatus);
            setSelectedSeats(prev => {
                const isSelected = prev.some(s => s.seatId === seat.seatId);
                if (isSelected) {
                    return prev.filter(s => s.seatId !== seat.seatId);
                }
                if (seat.seatStatus === 'AVAILABLE') {
                    return [...prev, seat];
                }
                return prev;
            });
        },
        []
    );

    const clearSelection = useCallback(() => {
        setSeats(prev => prev.map(s => (s.seatStatus === 'SELECTED' ? { ...s, seatStatus: 'AVAILABLE' } : s)));
        setSelectedSeats([]);
    }, []);

    const isLoading = useMemo(() => loadingMovie || loadingSeats || loadingDetail, [loadingMovie, loadingSeats, loadingDetail]);

    const handleFoodItemSelection = useCallback(
        (items: SelectedFoodItems[]) => {

            setSelectedFoodItems(items);

        },
        [selectedSeats]
    );

    // Handler cho combo
    const handleFoodComboSelection = useCallback(
        (combos: SelectedFoodCombos[]) => {
            setSelectedFoodCombos(combos);

        },
        [selectedSeats]
    );

    return (
        <AutoLayout child={
            <ConfigProvider
                theme={{ token: { colorPrimary: '#1890ff', borderRadius: 8 } }}
            >
                <div className={styles.app}>
                    <div className={styles.container}>
                        <div className={styles.mainContent}>
                            <div className={styles.leftColumn}>
                                {!isLoading && movieDetail && showtimeSeats && seats && showtimeDetail ? (
                                    <>
                                        <ShortMovieInfo
                                            movieDetail={movieDetail}
                                            room={showtimeSeats.cinemaRoomName}
                                            startTime={showtimeDetail.startTime.toString()}
                                        />
                                        {tabs==='Seat' ? (
                                            <SeatGrid
                                                seatHang={showtimeSeats.seatHang}
                                                seatCot={showtimeSeats.seatCot}
                                                seats={seats}
                                                selectedSeats={selectedSeats}
                                                onSeatSelect={handleSeatToggle}
                                            />
                                        ) : (
                                            <FoodSelection
                                                foodItems={foods}
                                                comboItems={combos}
                                                selectedFoodItems={selectedFoodItems}
                                                onFoodItemSelection={handleFoodItemSelection}
                                                selectedFoodCombos={selectedFoodCombos}
                                                onFoodComboSelection={handleFoodComboSelection}
                                            />
                                        )}

                                    </>
                                ) : (
                                    <div>Đang tải thông tin...</div>
                                )}
                            </div>
                            <div className={styles.rightColumn}>
                                {!isLoading && movieDetail && showtimeDetail && tabs && (
                                    <BookingSummary
                                        tabs={tabs}
                                        changeTab={setTabs}
                                        selectedSeats={selectedSeats}
                                        selectedFoodItems={selectedFoodItems}
                                        selectedFoodCombos={selectedFoodCombos}
                                        movieTitle={movieDetail.title}
                                        movieId={movieDetail.movieId}
                                        showtimeDetail={showtimeDetail}
                                        onClearSelection={clearSelection}
                                    />
                                )}
                            </div>
                        </div>
                    </div>
                </div>
            </ConfigProvider>
        }/>
    );
}

export default SeatAndFoodPage;