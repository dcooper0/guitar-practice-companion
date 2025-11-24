export default function SearchResults({onSelectTrack, results}){

    if (!Array.isArray(results)){
        return null;
    }

    return (
        <div>     
            {results.length === 0 && <p>No results found</p>} 
                
            
            {results.length > 0 && (
                <ul>
                {results.map(track => (
                    <li key={track.id}>
                    {track.name} - {track.artists[0].name}
                    <button onClick={() => onSelectTrack(track.id, track.name)}>Use for practice session</button>
                    </li>
                
                ))}
                </ul>
            )}
        </div>
    )
}