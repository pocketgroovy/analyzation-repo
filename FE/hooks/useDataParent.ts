import { DataParentContext, dataParentType } from "pages/_app"
import { useContext } from "react"

export const useDataParent = () => {
    const {dataParent, handleSubmit} = useContext(DataParentContext)
    return [dataParent, handleSubmit] as [dataParent: dataParentType, handleSubmit: (data: any)=>void];
}