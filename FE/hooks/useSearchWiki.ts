import { SearchWiki } from "pages/_app"
import { useContext } from "react"

export const useSearchWiki = () => {
    const {name, setName} = useContext(SearchWiki)
    return [name, setName];
}