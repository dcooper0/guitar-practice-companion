export default function LoadingScreen(){
    return (
        <div style={container}>
            <p>Loading...</p>
        </div>
    );
}

const container = {
  display: "flex",
  justifyContent: "center",
  alignItems: "center",
  height: "100vh",
  fontFamily: "sans-serif",
  fontSize: "1.2rem"
};