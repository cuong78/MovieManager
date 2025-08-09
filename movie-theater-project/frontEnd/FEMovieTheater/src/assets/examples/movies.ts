import { MovieResponse } from '../../interfaces/modules/movie.ts'; // Adjust path as needed

// Mock data for testing MovieList component
export const mockMovieData: MovieResponse[] = [
    {
        id: "1",
        name_en: "Spider-Man: No Way Home",
        name_vn: "Người Nhện: Không Còn Đường Về Nhà",
        release_date: new Date("2021-12-17"),
        production_company: "Sony Pictures Entertainment",
        duration: 148,
        version: "2D/3D",
        detail: "Peter Parker's secret identity is revealed to the entire world. Desperate for help, Peter turns to Doctor Strange to make the world forget that he is Spider-Man. The spell goes horribly wrong and shatters the multiverse, bringing in foes from other Spider-Man films who know that Peter Parker is Spider-Man.",
        image_url: "https://images.unsplash.com/photo-1635805737707-575885ab0820?w=400&h=600&fit=crop"
    },
    {
        id: "2",
        name_en: "Avengers: Endgame",
        name_vn: "Biệt Đội Siêu Anh Hùng: Hồi Kết",
        release_date: new Date("2019-04-26"),
        production_company: "Marvel Studios",
        duration: 181,
        version: "IMAX",
        detail: "After the devastating events of Avengers: Infinity War, the universe is in ruins. With the help of remaining allies, the Avengers assemble once more in order to reverse Thanos' actions and restore balance to the universe.",
        image_url: "https://images.unsplash.com/photo-1626814026160-2237a95fc5a0?w=400&h=600&fit=crop"
    },
    {
        id: "3",
        name_en: "Top Gun: Maverick",
        name_vn: "Phi Công Siêu Đẳng: Maverick",
        release_date: new Date("2022-05-27"),
        production_company: "Paramount Pictures",
        duration: 130,
        version: "4DX",
        detail: "After thirty years, Maverick is still pushing the envelope as a top naval aviator, but must confront ghosts of his past when he finds himself training a new generation of TOP GUN graduates for a specialized mission the likes of which no living pilot has ever seen.",
        image_url: "https://images.unsplash.com/photo-1540979388789-6cee28a1cdc9?w=400&h=600&fit=crop"
    },
    {
        id: "4",
        name_en: "Black Panther: Wakanda Forever",
        name_vn: "Báo Đen: Wakanda Bất Diệt",
        release_date: new Date("2022-11-11"),
        production_company: "Marvel Studios",
        duration: 161,
        version: "2D/3D",
        detail: "Queen Ramonda, Shuri, M'Baku, Okoye and the Dora Milaje fight to protect their nation from intervening world powers in the wake of King T'Challa's death. As the Wakandans strive to embrace their next chapter, the heroes must band together with the help of War Dog Nakia and Everett Ross.",
        image_url: "https://images.unsplash.com/photo-1578662996442-48f60103fc96?w=400&h=600&fit=crop"
    },
    {
        id: "5",
        name_en: "The Batman",
        name_vn: "Người Dơi",
        release_date: new Date("2022-03-04"),
        production_company: "Warner Bros. Pictures",
        duration: 176,
        version: "2D",
        detail: "In his second year of fighting crime, Batman uncovers corruption in Gotham City that connects to his own family while facing a serial killer known as The Riddler. Batman ventures into Gotham City's underworld when a sadistic killer leaves behind a trail of cryptic clues.",
        image_url: "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=400&h=600&fit=crop"
    },
    {
        id: "6",
        name_en: "Dune",
        name_vn: "Hành Tinh Cát",
        release_date: new Date("2021-10-22"),
        production_company: "Warner Bros. Pictures",
        duration: 155,
        version: "IMAX",
        detail: "Paul Atreides, a brilliant and gifted young man born into a great destiny beyond his understanding, must travel to the most dangerous planet in the universe to ensure the future of his family and his people. As malevolent forces explode into conflict over the planet's exclusive supply of the most precious resource in existence, only those who can conquer their fear will survive.",
        image_url: "https://images.unsplash.com/photo-1446776653964-20c1d3a81b06?w=400&h=600&fit=crop"
    },
    {
        id: "7",
        name_en: "Fast X",
        name_vn: "Quá Nhanh Quá Nguy Hiểm X",
        release_date: new Date("2023-05-19"),
        production_company: "Universal Pictures",
        duration: 141,
        version: "2D/3D",
        detail: "Over many missions and against impossible odds, Dom Toretto and his family have outsmarted and outdriven every foe in their path. Now, they must confront the most lethal opponent they've ever faced. Fueled by revenge, a terrifying threat emerges from the shadows of the past to shatter Dom's world and destroy everything -- and everyone -- he loves.",
        image_url: "https://images.unsplash.com/photo-1582140590026-e5a89ad6e9ad?w=400&h=600&fit=crop"
    },
    {
        id: "8",
        name_en: "Avatar: The Way of Water",
        name_vn: "Thế Thần - Dòng Chảy Của Nước",
        release_date: new Date("2022-12-16"),
        production_company: "20th Century Studios",
        duration: 192,
        version: "3D/IMAX",
        detail: "Set more than a decade after the events of the first film, Avatar: The Way of Water begins to tell the story of the Sully family, the trouble that follows them, the lengths they go to keep each other safe, the battles they fight to stay alive, and the tragedies they experience.",
        image_url: "https://images.unsplash.com/photo-1518709268805-4e9042af2176?w=400&h=600&fit=crop"
    },
    {
        id: "9",
        name_en: "John Wick: Chapter 4",
        name_vn: "Sát Thủ John Wick: Chương 4",
        release_date: new Date("2023-03-24"),
        production_company: "Lionsgate Films",
        duration: 169,
        version: "2D",
        detail: "John Wick uncovers a path to defeating The High Table. But before he can earn his freedom, Wick must face off against a new enemy with powerful alliances across the globe and forces that turn old friends into foes. With the price on his head ever increasing, John Wick takes the fight to the High Table as he seeks the most powerful players in the underworld, from New York to Paris to Osaka to Berlin.",
        image_url: "https://images.unsplash.com/photo-1489599162810-83c538b20d2a?w=400&h=600&fit=crop"
    },
    {
        id: "10",
        name_en: "Guardians of the Galaxy Vol. 3",
        name_vn: "Vệ Binh Dải Ngân Hà 3",
        release_date: new Date("2023-05-05"),
        production_company: "Marvel Studios",
        duration: 150,
        version: "2D/3D",
        detail: "Still reeling from the loss of Gamora, Peter Quill must rally his team to defend the universe and protect one of their own. If the mission is not completely successful, it could possibly lead to the end of the Guardians as we know them. In Marvel Studios' Guardians of the Galaxy Vol. 3 our beloved band of misfits are looking a bit different these days.",
        image_url: "https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?w=400&h=600&fit=crop"
    },
    {
        id: "11",
        name_en: "Scream VI",
        name_vn: "Tiếng Thét 6",
        release_date: new Date("2023-03-10"),
        production_company: "Paramount Pictures",
        duration: 122,
        version: "2D",
        detail: "Following the latest Ghostface killings, the four survivors leave Woodsboro behind and start a fresh chapter. In Scream VI, Melissa Barrera and Jenna Ortega return as sisters Sam and Tara Carpenter, and Jasmin Savoy Brown and Mason Gooding return as twins Mindy and Chad Meeks-Martin.",
        image_url: "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400&h=600&fit=crop"
    },
    {
        id: "12",
        name_en: "The Little Mermaid",
        name_vn: "Nàng Tiên Cá",
        release_date: new Date("2023-05-26"),
        production_company: "Walt Disney Pictures",
        duration: 135,
        version: "2D/3D",
        detail: "The youngest of King Triton's daughters, and the most defiant, Ariel longs to find out more about the world beyond the sea, and while visiting the surface, falls for the dashing Prince Eric. While mermaids are forbidden to interact with humans, Ariel must follow her heart. She makes a deal with the evil sea witch, Ursula, which gives her a chance to experience life on land.",
        image_url: "https://images.unsplash.com/photo-1544551763-46a013bb70d5?w=400&h=600&fit=crop"
    }
];

// Mock API response function for development/testing
export const getMockMovieData = (): Promise<MovieResponse[]> => {
    return new Promise((resolve) => {
        // Simulate API delay
        setTimeout(() => {
            resolve(mockMovieData);
        }, 1000);
    });
};

// Mock API response with error for testing error handling
export const getMockMovieDataWithError = (): Promise<any> => {
    return new Promise((_, reject) => {
        setTimeout(() => {
            reject({
                response: {
                    data: {
                        statusCode: 500,
                        errorMessages: ["Server error occurred", "Database connection failed"]
                    }
                }
            });
        }, 1000);
    });
};

// Mock empty data for testing empty state
export const getMockEmptyMovieData = (): Promise<MovieResponse[]> => {
    return new Promise((resolve) => {
        setTimeout(() => {
            resolve([]);
        }, 1000);
    });
};