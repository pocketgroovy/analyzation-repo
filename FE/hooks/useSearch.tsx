import { useMemo, useState } from "react"

export const useSearch = (arr: any[], status: any[], jobType: any) => {
    const [listCastResult, setListCastResult] = useState(arr);
    const listFilters = useMemo(() => {
        const object: any = {};
        status.forEach((option) => {
            object[option] = arr.filter(cast => {
                console.log(cast)
                if (jobType === 1 && option === 2) {
                    return cast.subscriberStatus === 2 || cast.subscriberStatus === 4;
                } else if (jobType === 0 && option === 1) {
                    return cast.subscriberStatus === 2 && cast.settlementStatus === 0;
                } else if (jobType === 0 && option === 2) {
                    return cast.subscriberStatus === 2 && (cast.settlementStatus === 1 || cast.settlementStatus === 2);
                } else {
                    return cast.subscriberStatus === option;
                }
            });
        });
        object[""] = arr;
        return object;
      }, []);
      return [listCastResult, setListCastResult, listFilters];
}