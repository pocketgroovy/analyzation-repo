import { AppProps } from 'next/app'
import { store } from '../store/store'
import { CookiesProvider, useCookies } from 'react-cookie'
import { Provider } from 'react-redux'
import '@fortawesome/fontawesome-svg-core/styles.css' // import Font Awesome CSS
import { config } from '@fortawesome/fontawesome-svg-core'
import './base.css'
import '../styles/globals.css'
import './styleModal.css'
import './apexChart.css'
import React, { useEffect } from 'react'
import { useRouter } from 'next/router'

config.autoAddCss = false // Tell Font Awesome to skip adding the CSS automatically since it's being imported above
interface ContextSearchType {
  name: string
  setName: any
}

const dataInit = {
  resultSearch: {
    googleSearchCastId: 36,
    searchKey: '徒競母',
    wikiLink: '99',
    profileCode: null,
  },
}

export interface dataParentType {
  isAcceptNote?: boolean
  resultSearch?: any
  resultWikiAccept?: any
  resultUpdateProfile?: any
  castRank?: any
  childOfStep2?: number
  childOfStep1?: number
  selectedOfferEvent?: any
  selectedOfferAgreement?: any
  selectedOfferSNS?: any
  resultOfferEvent?: any
  resultOfferAgreement?: any
  resultOfferSNS?: any
  [key: string]: any
}
interface ContextDataParentType {
  dataParent: dataParentType
  handleSubmit: any
}
export const SearchWiki = React.createContext({} as ContextSearchType)
export const DataParentContext = React.createContext({} as ContextDataParentType)

function MyApp({ Component, pageProps }: AppProps) {
  const [cookies, setCookie, removeCookie] = useCookies()
  const router = useRouter()
  const [name, setName] = React.useState('')
  const [dataParent, setDataParent] = React.useState<dataParentType>(dataInit)
  const handleSubmit = (data: any) => {
    setDataParent((preState) => ({ ...preState, ...data }))
  }
  const valueName: ContextSearchType = {
    name,
    setName,
  }
  const valueDataParent: ContextDataParentType = {
    dataParent,
    handleSubmit,
  }
  useEffect(() => {
    if (!router.asPath.includes('/cast/bank/') && !router.asPath.includes('/cast/invoice')) {
      removeCookie('bankAccountInfo', { path: '/' })
    }
  }, [removeCookie, router])

  return (
    <CookiesProvider>
      <Provider store={store}>
        <SearchWiki.Provider value={valueName}>
          <DataParentContext.Provider value={valueDataParent}>
            <Component {...pageProps} />
          </DataParentContext.Provider>
        </SearchWiki.Provider>
      </Provider>
    </CookiesProvider>
  )
}
export default MyApp
