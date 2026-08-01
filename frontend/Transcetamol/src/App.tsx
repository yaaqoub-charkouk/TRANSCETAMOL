import {Routes, Route} from 'react-router'
import HomePage from "./pages/Home.tsx";


export default function App()
{
  return (
    <>
    <Routes>
      <Route path='/' element={<HomePage />}/>
      <Route path='/#about' element={<HomePage />}/>
      <Route path='/#contact' element={<HomePage />}/>
      {/* //For the other routes */}
      {/* <Route path='*' element={<NotFound />} */}
    </Routes>
    </>
  );
}
