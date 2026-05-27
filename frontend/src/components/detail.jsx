import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { 
    Card, 
    Typography, 
    Button, 
    Tag, 
    Rate, 
    Divider, 
    Breadcrumb, 
    Space,
    Image,
    Spin,
    message
} from 'antd';
import { 
    ShoppingCartOutlined, 
    CreditCardOutlined, 
    ArrowLeftOutlined,
    BookOutlined
} from '@ant-design/icons';
import ApiService from "../services/ApiService";

const { Title, Paragraph, Text } = Typography;

const BookDetail = () => {
    const { id } = useParams();
    const navigate = useNavigate();
    const [book, setBook] = useState(null);
    const [loading, setLoading] = useState(true);
    const [addingToCart, setAddingToCart] = useState(false);

    // 从后端API获取单本书籍详情
    useEffect(() => {
        setLoading(true);
        ApiService.book.getById(id)
            .then(data => {
                setBook(data);
                setLoading(false);
            })
            .catch(err => {
                console.error('获取书籍详情失败:', err);
                setBook(null);
                setLoading(false);
            });
    }, [id]);

    // 加入购物车
    const handleAddToCart = async () => {
        setAddingToCart(true);
        try {
            await ApiService.cart.addItem(parseInt(id));
            message.success('已加入购物车！');
        } catch (err) {
            if (err.message && err.message.includes('未登录')) {
                message.warning('请先登录');
                navigate('/login');
            } else {
                message.error('加入购物车失败：' + err.message);
            }
        } finally {
            setAddingToCart(false);
        }
    };

    // 立即购买（加入购物车后跳转）
    const handleBuyNow = async () => {
        setAddingToCart(true);
        try {
            await ApiService.cart.addItem(parseInt(id));
            navigate('/carts');
        } catch (err) {
            if (err.message && err.message.includes('未登录')) {
                message.warning('请先登录');
                navigate('/login');
            } else {
                message.error('操作失败：' + err.message);
            }
        } finally {
            setAddingToCart(false);
        }
    };
    
    if (loading) {
        return (
            <div style={{ textAlign: 'center', padding: '5rem' }}>
                <Title level={3}>加载中...</Title>
                {/* 或者使用 Antd 的 Spin 组件 */}
                <Spin size="large" />
            </div>
        );
    }
    if (!book) {
        return (
            <div style={{ textAlign: 'center', padding: '5rem' }}>
                <Title level={3}>404 - 书籍不存在</Title>
                <Button type="primary" icon={<ArrowLeftOutlined />} onClick={() => navigate('/')}>
                    返回首页
                </Button>
            </div>
        );
    }

    return (
        <div className="main-content" >
            
            {/* 面包屑导航 */}
            <Breadcrumb className='detail-breadcrumb'>
                <Breadcrumb.Item href="/">首页</Breadcrumb.Item>
                <Breadcrumb.Item>{book.title}</Breadcrumb.Item>
            </Breadcrumb>

            <Card bordered={false} className='detail-page'>
                <div 
                style={{ display: 'flex', gap: 48, flexWrap: 'wrap' }}
                >
                    
                    {/* 左侧：书籍封面 */}
                    <div 
                    // style={{ flex: '0 0 300px' }}
                    >
                        <Image
                            src={book.image}
                            alt={book.title}
                            className='detail-cover'
                        />
                    </div>

                    {/* 右侧：书籍信息 */}
                    <div 
                    className='detail-info'
                    >
                        <Title level={2} className='detail-title'>{book.title}</Title>
                        
                        <Space size="large" style={{ marginBottom: 16 }}>
                            <Text type="secondary">作者：<Text strong>{book.author}</Text></Text>
                            <Tag color="blue">{book.category || '文学'}</Tag>
                            <Rate disabled defaultValue={4.5} style={{ fontSize: 14 }} />
                            <Text type="secondary">(128 条评价)</Text>
                        </Space>

                        <Divider />

                        <Paragraph type="secondary"
                        className='detail-description'
                        >
                            <strong>作品简介：</strong><br />
                            {book.description || '暂无简介'}
                        </Paragraph>

                        <Divider />

                        {/* 价格与操作区域 */}
                        <div 
                        // style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginTop: 24 }}
                        >
                            <div>
                                <Text type="secondary" style={{ fontSize: 14 }}>售价</Text>
                                <div className='detail-price'>
                                    ¥{book.price}
                                </div>
                            </div>

                            <Space size="middle">
                                <Button 
                                    size="large" 
                                    icon={<ShoppingCartOutlined />}
                                    className='btn-cart'
                                    onClick={handleAddToCart}
                                    loading={addingToCart}
                                >
                                    加入购物车
                                </Button>
                                <Button 
                                    type="primary" 
                                    size="large" 
                                    icon={<CreditCardOutlined />}
                                    onClick={handleBuyNow}
                                    loading={addingToCart}
                                >
                                    立即购买
                                </Button>
                            </Space>
                        </div>
                    </div>
                </div>
            </Card>
        </div>
    );
};

export default BookDetail;