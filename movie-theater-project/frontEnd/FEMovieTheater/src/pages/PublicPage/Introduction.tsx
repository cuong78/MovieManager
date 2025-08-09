import React from "react";
import UserLayout from "../../layouts/UserLayout/UserLayout.tsx";
import {ComponentTitle} from "../../components/common/Text.tsx";
import {IntroductionImage} from "../../components/common/Image.tsx";

const Introduction: React.FC = () => {

    return (
        <UserLayout children={
            <div className={"mainFrame"}>
                <div className={"mainContainer"}>
                    <ComponentTitle text={"About Us"}/>
                    <p className={"introductionText"}>
                        Welcome to MovieTheater – your trusted companion for a smooth, dependable, and truly enjoyable
                        movie ticket booking experience. From the moment we launched, our mission has been fueled by a
                        deep love for cinema and a desire to revolutionize the way people discover and engage with the
                        world of film. We believe that the magic of movies begins long before the opening credits roll,
                        and that booking a ticket should be as exciting and effortless as watching the movie itself.
                    </p>

                    <IntroductionImage
                        imgUrl={"https://static.vecteezy.com/system/resources/previews/002/236/321/non_2x/movie-trendy-banner-vector.jpg"}
                        imgLabel={"Enjoy a seamless ticket booking experience with the latest showtimes, premium seating, and exclusive deals. Dive into the world of cinema with us!"}/>

                    <p className={"introductionText"}>
                        Whether you're someone who enjoys catching the latest blockbuster with friends or a passionate cinephile in search of rare, independent films, MovieTheater is designed to meet your needs. Our platform brings together an intuitive browsing experience, real-time seat selection, and secure booking—all in one place. We're here to ensure that your journey from choosing a film to settling into your seat is smooth, satisfying, and perfectly in tune with your love of cinema.
                    </p>

                    <IntroductionImage
                        imgUrl={"https://nativespeaker.vn/uploaded/page_1601_1712215670_1713753865.jpg"}
                        imgLabel={"Experience comfort and style at MovieTheater's state-of-the-art cinema"}/>

                    <ComponentTitle text={"Our Story"}/>
                    <p className={"introductionText"}>
                        MovieTheater was founded by a group of cinema enthusiasts who recognized the need for a
                        user-friendly, efficient booking platform in a rapidly evolving entertainment landscape.
                        What began as a small startup with a handful of features has grown into a comprehensive
                        service that caters to millions of customers across multiple regions. Driven by innovation
                        and fueled by feedback, we have continuously expanded our offerings—from real-time showtime
                        updates to advanced seat selection tools—to ensure that every aspect of the ticket booking
                        process meets and exceeds today’s digital standards.
                    </p>

                    <IntroductionImage
                        imgUrl={"https://www.tft.ucla.edu/app/uploads/2024/09/Theater-Season-Hero-aspect-ratio-1384-932-1200x808.jpg"}
                        imgLabel={"Immersive viewing with a giant screen and premium seating"}/>

                    <ComponentTitle text={"Our Mission"}/>
                    <p className={"introductionText"}>
                        Our mission at MovieTheater is simple: to bring people closer to the magic of cinema. We
                        believe that movies have the power to inspire, entertain, and unite communities, and we
                        strive to remove every barrier between audiences and the stories they love. By leveraging
                        cutting-edge technology, strategic partnerships, and an unwavering focus on customer
                        satisfaction, we aim to deliver the fastest, most intuitive, and most reliable ticketing
                        experience in the industry.
                    </p>

                    <IntroductionImage
                        imgUrl={"https://dnm.nflximg.net/api/v6/2DuQlx0fM4wd1nzqm5BFBi6ILa8/AAAAQRC29H19twWKcTZ9Zpg4biJbGNaHF2GGIYNcLt4eZ6fvwugUJbuKxTjjMFPCS-y5P3ZePL57rupDtSkyUIJhv3P8leMJGMzszuG2CHNd65NwWPu5LeKxQkRNfNMHmxAwt7tmQZFk1VIrBd1aXr2AR5DM.jpg?r=5b1"}
                        imgLabel={"Spacious lobby and convenient ticketing area to welcome every guest"}/>

                    <ComponentTitle text={"Why Choose MovieTheater?"}/>
                    <p className={"introductionText"}>
                        In a crowded market of ticketing platforms, MovieTheater stands out for its blend of
                        technology, trustworthiness, and tailored service. Our smart recommendation engine suggests
                        films based on your viewing history, while our interactive seating maps give you full
                        control over your spot in the theater. Moreover, our 24/7 customer support team is always on
                        hand to assist with bookings, refunds, and any questions you may have.
                    </p>

                    <ComponentTitle text={"Community and Collaboration"}/>
                    <p className={"introductionText"}>
                        At MovieTheater, we view our customers as part of a vibrant, global community of film
                        lovers. Through partnerships with independent theaters, filmmakers, and cultural
                        organizations, we host exclusive events, Q&A sessions, and screenings that bring people
                        together in celebration of the art of cinema. We also actively support local film festivals
                        and community initiatives, allocating a portion of our proceeds to nurture emerging talent
                        and underrepresented voices in the film industry.
                    </p>

                    <ComponentTitle text={"Looking Ahead"}/>
                    <p className={"introductionText"}>
                        As we continue to grow, our vision remains clear: to be the world’s most loved and trusted
                        movie ticketing platform. We are exploring augmented reality previews, AI-driven
                        personalized recommendations, and eco-friendly ticketing solutions to reduce paper waste.
                        Each innovation is designed with one goal in mind—to enhance your moviegoing experience and
                        ensure that every trip to the theater is memorable.
                    </p>

                    <ComponentTitle text={"Join Us"}/>
                    <p className={"introductionText"}>
                        Whether you’re planning a solo outing, a date night, or a family adventure, MovieTheater is
                        here to guide you every step of the way. Sign up today to access exclusive benefits, earn
                        loyalty points, and discover the latest cinematic offerings tailored just for you. Thank you
                        for choosing MovieTheater—where every ticket is your ticket to a world of stories.
                    </p>

                    <IntroductionImage
                        imgUrl={"https://img.freepik.com/free-vector/home-movie-background-with-popcorn_1419-1852.jpg?semt=ais_items_boosted&w=740"}
                        imgLabel={"Professional and friendly staff always ready to help"}/>
                </div>
            </div>
        }/>
    );
}

export default Introduction;