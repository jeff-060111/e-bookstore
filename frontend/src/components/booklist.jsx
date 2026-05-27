import React from "react";
import { useBooks } from "../hooks/useBooks";
import BookCard from "./bookcard";
import { Carousel, Spin } from "antd";
import img1 from '../img/hongloumeng.jpg'
import img2 from '../img/rulin.jpg'
import img3 from '../img/shuihuzhuan.jpg'
// import Link from "antd/es/typography/Link";
import { Link } from "react-router-dom";
const bannerImages = [
    { id: 1, url: img1, alt: 'Hong Lou Meng' },
    { id: 5, url: img2, alt: 'Ru Lin Wai Shi' },
    { id: 2, url: img3, alt: 'Shui Hu Zhuan' },
];
const BookList = () => {
    const { books, loading } = useBooks();

    if (loading) {
        return <div className="load">加载中...</div>;
    }

    return (
        <>
            <div 
            className="main-content"
            >
             <Carousel 
                autoplay 
                autoplaySpeed={2000} 
                // effect="fade" 
                dots={{ className: 'custom-dots' }}
                
            >
        {bannerImages.map((banner) => (
            <Link to={`/book/${banner.id}`}>
                <div key={banner.id}>
                <div 
                 className="banner-container"
                >
                    <img 
                        src={banner.url} 
                        alt={banner.alt} 
                        className="banner-slider"
                    />
                    
                
                </div>
            </div>
            </Link>
            
        ))}
    </Carousel>

            {/* 2. 书籍网格 */}
            <div className="book-grid">
                {books.map(book => (
                        <BookCard key={book.id} book={book} />

                ))}
            </div>
        </div>
            {/* <main className="main-content">
                <div className="banner-container">
                    <div className="banner-slider">
                        <div className="banner-slide slide-1"></div>
                        <div className="banner-slide slide-2"></div>
                        <div className="banner-slide slide-3"></div>
                    </div>
                    <div className="banner-indicators">
                        <span className="indicator1"></span>
                        <span className="indicator2"></span>
                        <span className="indicator3"></span>
                    </div>
                </div>

                <div className="book-grid">
                    {
                        books.map(book => (
                            
                            <BookCard key={book.id} book={book} />
                        ))
                    }
                </div>
            </main> */}
        </>
    );
};

export default BookList;