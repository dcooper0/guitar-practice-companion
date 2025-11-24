  import { useState, useEffect} from "react";


  export default function useAuth(){
    const [loading, setLoading] = useState(true);
    const [isAuthenticated, setIsAuthenticated] = useState(false);


    useEffect( ()=> {

        async function checkAuth(){
            
            try {
                const response = await fetch(`/api/me`, {credentials:"include"});
                if (response.ok) {
                    setIsAuthenticated(true);
                } else {
                    setIsAuthenticated(false);
                }
            } catch {
                setIsAuthenticated(false);
            } finally {
                setLoading(false);
            }

        }    
        
        checkAuth();

    }, []);

    return {loading, isAuthenticated};
  }
  

