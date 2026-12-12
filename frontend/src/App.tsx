import { useSession } from "./useSession";
import LoginForm from "./components/LoginForm";
import SessionBar from "./components/SessionBar";
import TripDashboard from "./components/TripDashboard";

const App = () => {
    const { session, login, logout } = useSession();

    return (
        <main className="app">
            <h1 className="app__title">TripBuddy</h1>
            {session ? (
                <>
                    <SessionBar session={session} onLogout={logout} />
                    <TripDashboard
                        session={session}
                        onSessionExpired={logout}
                    />
                </>
            ) : (
                <LoginForm onLogin={login} />
            )}
        </main>
    );
};

export default App;
