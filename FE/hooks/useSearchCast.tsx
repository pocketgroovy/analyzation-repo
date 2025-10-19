import { useMemo, useState } from "react"

export const useSearch = (arr: any[], status: any[]) => {
    const [listCastResult, setListCastResult] = useState(arr);
    const listFilters = useMemo(() => {
        const object: any = {};
        status.forEach((option) => {
            object[option] = arr.filter(cast => cast.status === option);
        }); 
        object[""] = arr;
        return object;
      }, []);
      return [listCastResult, setListCastResult, listFilters];
}