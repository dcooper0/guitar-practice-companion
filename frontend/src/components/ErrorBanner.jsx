export default function ErrorBanner({message}){
    if (!message){
        return null;
    }

    return (
        <div style={{
            background: "#ffdddd",
            border: "1px solid #ff5555",
            padding: "0.5rem 1rem",
            marginBottom: "1rem",
            fontWeight: "bold"
        }}>
            {message}
        </div>
    );
}