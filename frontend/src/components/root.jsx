import { 
    Link,
    Outlet,
    useLocation,
    useNavigate
} from 'react-router-dom';
 import { 
    Layout, 
    Menu, 
    Input, 
    Avatar, 
    Space, 
    Typography, 
    Badge,
    Button,
    Dropdown
} from 'antd';
import { 
    BookOutlined, 
    ShoppingCartOutlined, 
    FileTextOutlined, 
    UserOutlined, 
    SearchOutlined,
    LogoutOutlined
} from '@ant-design/icons';
import avatarImg from '../img/avatar.jpg';
import { useState, useEffect } from 'react';
import ApiService from '../services/ApiService';

const { Header, Sider, Content } = Layout;
const { Title } = Typography;

export default function Root(){
    const location = useLocation();
    const navigate = useNavigate();
    const [username, setUsername] = useState('Guest');
    const [loading, setLoading] = useState(true);
    const [searchKeyword, setSearchKeyword] = useState('');

    // 获取当前登录用户信息
    const fetchUserInfo = () => {
        fetch('http://localhost:8080/api/v1/users/me', {
            credentials: 'include'
        })
        .then(res => {
            if (res.ok) {
                return res.json();
            }
            return null;
        })
        .then(data => {
            if (data && data.username) {
                setUsername(data.username);
            } else {
                setUsername('Guest');
            }
            setLoading(false);
        })
        .catch(err => {
            console.error('获取用户信息失败:', err);
            setUsername('Guest');
            setLoading(false);
        });
    };

    // 每次路由变化时重新获取用户信息
    useEffect(() => {
        fetchUserInfo();
    }, [location.pathname]);

    // 搜索功能
    const handleSearch = (value) => {
        if (value.trim()) {
            // 简单实现：跳转到首页并搜索（后续可优化）
            navigate(`/?search=${encodeURIComponent(value.trim())}`);
        }
    };

    // 登出
    const handleLogout = () => {
        ApiService.user.logout()
            .then(() => {
                setUsername('Guest');
                navigate('/login');
            })
            .catch(err => {
                console.error('登出失败:', err);
                // 即使失败也清除本地状态
                setUsername('Guest');
                navigate('/login');
            });
    };

    //获取当前路径
    const selectedKey = location.pathname === '/' ? ['books'] : [location.pathname.substring(1)];
    const menuItems = [
        {
            key: 'books',
            icon: <BookOutlined />,
            label: <Link to="/">Books</Link>,
        },
        {
            key: 'carts',
            icon: <ShoppingCartOutlined />,
            label: <Link to="/carts">My Cart</Link>,
        },
        {
            key: 'orders',
            icon: <FileTextOutlined />,
            label: <Link to="/orders">My Orders</Link>,
        },
        {
            key: 'profile',
            icon: <UserOutlined />,
            label: <Link to="/profile">My Profile</Link>,
        },
    ];

    // 用户下拉菜单
    const userMenuItems = username !== 'Guest' ? [
        {
            key: 'profile',
            icon: <UserOutlined />,
            label: <Link to="/profile">个人资料</Link>,
        },
        {
            key: 'logout',
            icon: <LogoutOutlined />,
            label: '退出登录',
            onClick: handleLogout,
        },
    ] : [
        {
            key: 'login',
            icon: <UserOutlined />,
            label: <Link to="/login">登录</Link>,
        },
        {
            key: 'register',
            icon: <UserOutlined />,
            label: <Link to="/register">注册</Link>,
        },
    ];

    return(
        <>
            <Layout style={{ minHeight: '100vh' }}>
                <Header className='header'>
                    <Title level={3} className='logo'>
                        📚BookStore
                    </Title>
                    <Input
                    placeholder='Search books...'
                    prefix={<SearchOutlined/>}
                    className='search-bar-wrapper'
                    value={searchKeyword}
                    onChange={(e) => setSearchKeyword(e.target.value)}
                    onPressEnter={() => handleSearch(searchKeyword)}
                    />
                     <Space className='user-info' size="large">
                        <span className='user-name'>
                            {loading ? 'Loading...' : `Hi, ${username}`}
                        </span>
                        <Dropdown menu={{ items: userMenuItems }} placement="bottomRight">
                            <Avatar className='user-avatar' src={avatarImg} alt="User Avatar" icon={<UserOutlined />} style={{ cursor: 'pointer' }} />
                        </Dropdown>
                    </Space>
                </Header>
                <Layout>
            {/* 侧边栏 */}
            <Sider width={200} theme="light" className='sidebar'>
                <Menu
                    mode="inline"
                    selectedKeys={selectedKey}
                    items={menuItems}
                />
            </Sider>

            {/* 主要内容区域 */}
            <Layout className='main-container'> 
                <Content 
                >
                    <Outlet />
                </Content>
            </Layout>
        </Layout>
            </Layout>
        </>
    )
}
