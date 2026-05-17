import { createBrowserRouter, RouterProvider }  from "react-router-dom";
// import './App.css';
import "./css/books.css"
import "./css/detail.css"
import "./css/cart.css"
import "./css/order.css"
import "./css/profile.css"
import Root from "./components/root";
import ErrorPage from "./error-page";
import BookList from "./components/booklist";
import BookDetail from "./components/detail";
import Cart from "./components/cart";
import Orders from "./components/order";
import Profile from "./components/profile";
import Login from "./components/login";
import Register from "./components/register";
const router = createBrowserRouter(
    [
      {
        path: "/",
        element: <Root/>,
        errorElement: <ErrorPage />,
        children:[
          {
            index: true,
            element: <BookList/>,
            errorElement: <ErrorPage />,
          }
          ,
          {
            path: "/book/:id",
            element: <BookDetail/>,
            errorElement: <ErrorPage />,
          }
          ,
          {
            path: "/carts",
            element: <Cart/>,
            errorElement: <ErrorPage />,

          }
          ,
          {
            path: "/orders",
            element: <Orders/>,
            errorElement: <ErrorPage />,
          }
          ,
          {
            path: "/profile",
            element: <Profile/>,
            errorElement: <ErrorPage />,
          }
          
        ]
      },
      {
        path: "/login",
        element: <Login/>,
        errorElement: <ErrorPage />,
      },
      {
        path: "/register",
        element: <Register/>,
        errorElement: <ErrorPage />,
      }

    ]
  )
function App() {
  

  return (
    <>
      <RouterProvider router={router} />
    </>
  )
}

export default App
