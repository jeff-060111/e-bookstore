import React from "react";
import { Link } from "react-router-dom";
import { Card, Typography, Image } from "antd";
const { Title, Text } = Typography;
export default function BookCard({ book }) {
    return (
        <Link to={`/book/${book.id}`} className='book-link'>
            <Card
                hoverable // 4. 鼠标悬停时产生浮起效果
                className="book-card" // 固定宽度，高度自适应
                cover={
                    // 5. 使用 AntD Image 组件处理封面图
                    <Image
                        alt={book.title}
                        src={book.image}
                        className="book-cover"
                        preview={false} // 6. 禁用点击图片放大的默认行为（因为我们要跳转）
                    />
                }
            >
                {/*卡片内容区域 */}
                <Card.Meta
                className="book-info"
                    title={
                        <Text strong ellipsis={{ tooltip: book.title } } className="book-title">
                            {book.title}
                        </Text>
                    }
                    description={
                        <Text strong className="book-price">
                            ¥{book.price}
                        </Text>
                    }
                    
                />
            </Card>
        </Link>
        // <Link to={`/book/${book.id}`} className="book-link">
        //     <div className="book-card">
        //         <img 
        //             src={book.image}  // 直接用 image
        //             alt={book.title}  // 直接用 title
        //             className="book-cover"
        //         />
        //         <div className="book-info">
        //             <h3 className="book-title">{book.title}</h3>
        //             <p className="book-price">¥{book.price}</p>
        //         </div>
        //     </div>
        // </Link>
    );
}