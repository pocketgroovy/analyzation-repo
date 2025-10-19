import { useSelector } from 'react-redux'

const useLoading = () => {
  const loadingData = useSelector((state: any) => state?.loading)

  return { loadingData }
}

export default useLoading
