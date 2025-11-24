export default function LoginPage(){
    return(
        <div style={container}>
            <h1>Guitar Practice Companion</h1>
            <p>Track your guitar practice sessions with your Spotify account.</p>

            <a href="http://127.0.0.1:8080/oauth2/authorization/spotify" style={loginBtn}>
            Log in with Spotify
            </a>
        </div>
    );
}

const container = {
    display: "flex",
    flexDirection: "column",
    alignItems: "center",
    justifyContent: "center",
    height: "100vh",
    textAlign: "center",
    gap: "1rem",
    fontFamily: "sans-serif"
}

const loginBtn = {
  padding: "0.6rem 1.3rem",
  background: "#1DB954",
  color: "white",
  textDecoration: "none",
  borderRadius: "4px",
  fontSize: "1.1rem"
};