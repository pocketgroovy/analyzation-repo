import { Box, Stack } from '@mui/material'
import _ from 'lodash'
import { TitlePageMolecule, WrapperLazyLoad } from '../molecules'
import { useEffect, useState, useCallback, useMemo } from 'react'
import { ItemBanks, SearchBank } from '../organisms'
import { useRouter } from 'next/router'
import myPageApi from 'services/mypageResource'
import { TItemBank } from '../organisms/ItemBanks'

export type TMH0005TemplateProps = {
  defaultValue?: any
  configAPI: any
  handleNextStep?: (value?: any) => void
}

const MH0005Template = ({ configAPI, defaultValue, handleNextStep }: TMH0005TemplateProps) => {
  const router = useRouter()
  const [searchValue, setSearchValue] = useState<string>('')
  const [itemBanks, setItemBanks] = useState<Array<TItemBank>>([])
  const [pageNumber, setPageNumber] = useState<number>(0)
  const [loading, setLoading] = useState<boolean>(false)
  const initValue = useMemo(
    () =>
      defaultValue?.bankCode && defaultValue?.bankName
        ? { code: defaultValue?.bankCode, name: defaultValue?.bankName }
        : undefined,
    [defaultValue?.bankCode, defaultValue?.bankName]
  )

  const handleToSearch = () => {
    router.push('/cast/bank/2/search')
  }

  const handleClickItem = (item: TItemBank) => {
    handleNextStep?.(item)
  }

  const fetchData = useCallback(
    async (pageNumber: number, fullWidthKana?: string) => {
      try {
        setLoading(true)
        const data = await myPageApi.getBanks(configAPI, { pageNumber, fullWidthKana })
        if (data?.data) {
          const items = _.uniqBy(
            [initValue, ...data?.data].filter((item) => item),
            (item) => item.code
          ).slice(0, 6)
          setItemBanks(items)
          setPageNumber(pageNumber)
          setLoading(false)
        }
      } catch (error) {
        setLoading(true)
      }
    },
    [configAPI, initValue]
  )

  useEffect(() => {
    fetchData(1)
  }, [fetchData])

  return (
    <Stack direction="column" flexGrow={1}>
      <Stack sx={{ boxShadow: '0 0 4px 0 rgba(0, 0, 0, 0.02)' }} flexDirection={'column'} flexGrow={1}>
        <TitlePageMolecule title="振込先の金融機関を選択" />
        <Box flexGrow={1} position={'relative'}>
          <Box position={'absolute'} top={0} left={0} width={'100%'} height={'100%'}>
            <WrapperLazyLoad>
              <ItemBanks selectedItem={initValue} itemBanks={itemBanks} handleClickItem={handleClickItem} />
            </WrapperLazyLoad>
          </Box>
        </Box>
      </Stack>
      <Stack sx={{ margin: '20px' }} flexGrow={0}>
        <SearchBank
          searchTitle="他の金融機関を指定"
          searchValue={''}
          setSearchValue={setSearchValue}
          onFocusInput={handleToSearch}
          showButton={false}
        />
      </Stack>
    </Stack>
  )
}

export default MH0005Template
