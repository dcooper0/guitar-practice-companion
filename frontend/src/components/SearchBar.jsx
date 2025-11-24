import { useState } from "react";

export default function SearchBar({ onSearch, loading }) {
  const [artist, setArtist] = useState("");
  const [song, setSong] = useState("");

  function handleSubmit(e) {
    e.preventDefault();
    onSearch(artist, song);
  }

  return (
    <div>

      <form onSubmit={handleSubmit}>
        <input
          type="text"
          placeholder="artist"
          value={artist}
          onChange={(e) => setArtist(e.target.value)}
        />

        <input
          type="text"
          placeholder="track name"
          value={song}
          onChange={(e) => setSong(e.target.value)}
        />

        <button type="submit" disabled={loading}>
          {loading ? "Searching..." : "Search"}
        </button>
      </form>
    </div>
  );
}
