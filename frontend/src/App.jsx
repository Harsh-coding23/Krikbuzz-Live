import { BrowserRouter, Route, Routes } from 'react-router-dom'
import Navbar from './components/Navbar'
import HomePage from './pages/HomePage'
import LiveMatchPage from './pages/LiveMatchPage'
import PredictionsPage from './pages/PredictionsPage'
import LeaderboardPage from './pages/LeaderboardPage'
import ChatPage from './pages/ChatPage'
import { LoginPage, SignupPage } from './pages/AuthPages'
import ProfilePage from './pages/ProfilePage'

function NotFound() {
  return <main className="page-container content-page"><span className="eyebrow">404 · NOT FOUND</span><h1>That page is out of play.</h1><a className="text-link" href="/">Back to the home page</a></main>
}

export default function App() {
  return <BrowserRouter><div className="app-shell"><Navbar /><Routes>
    <Route path="/" element={<HomePage />} /><Route path="/live" element={<LiveMatchPage />} />
    <Route path="/predictions" element={<PredictionsPage />} /><Route path="/leaderboard" element={<LeaderboardPage />} />
    <Route path="/chat" element={<ChatPage />} /><Route path="/login" element={<LoginPage />} />
    <Route path="/signup" element={<SignupPage />} /><Route path="/profile" element={<ProfilePage />} />
    <Route path="*" element={<NotFound />} />
  </Routes><footer className="site-footer"><span className="brand"><span className="brand-mark">K</span>krikbuzz<span className="brand-live">.live</span></span>
    <span>Cricket, in the moment.</span><span>Live match data · Fan-powered moments</span></footer></div></BrowserRouter>
}
