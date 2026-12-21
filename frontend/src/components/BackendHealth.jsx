import { useState} from 'react';

function BackendHealth(){
    const [status , setStatus]= useState('Not Checked');
    const [loading , setLoading]=useState(false);

    async function checkBackendHealth(){
        setLoading(true);

        try {
            const response = await fetch('/actuator/health');

            if(!response.ok){
                throw new Error('Health check failed')
            }
            const data= await response.json();
            setStatus(data.status ?? 'UNKNOWN');
        }catch (error) {
            console.error(error);
            setStatus('Unavailable');
        }finally {
            setLoading(false);
        }
    }

    return(
        <section>
            <h2>Backend Health</h2>
            <p>Status: {status}</p>

            <button
            onClick={checkBackendHealth}
            disabled={loading}
            >
                {loading ? 'Checkinng...' : 'Check Backend Health'}

            </button>
        </section>
    );
}

export default BackendHealth;