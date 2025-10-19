import { Box, Button, Grid, Stack, Typography } from '@mui/material'
import { TitlePageMolecule, WrapperLazyLoad } from '../molecules'
import { ItemBanks, NotFoundBank, SearchBank } from '../organisms'
import { useCallback, useEffect, useState } from 'react'
import { useRouter } from 'next/router'
import { TItemBank } from '../organisms/ItemBanks'
import myPageApi from 'services/mypageResource'

export type TStep2SearchTemplateProps = {
  configAPI: any
  handleCancelStep?: () => void
  handleNextStep?: (value?: any) => void
}
const Step2SearchTemplate = ({ configAPI, handleCancelStep, handleNextStep }: TStep2SearchTemplateProps) => {
  const router = useRouter()
  const [searchValue, setSearchValue] = useState<string>('')
  const [itemBanks, setItemBanks] = useState<Array<TItemBank>>([])
  const [loading, setLoading] = useState<boolean>(false)
  const [pageNumber, setPageNumber] = useState<number>(0)
  const [total, setTotal] = useState<number>(-1)

  const handleClickItem = (item: TItemBank) => {
    handleNextStep?.(item)
  }

  useEffect(() => {
    // const checkRegex = /^([ァ-ン]|ー|[a-zA-Z0-9]|\s)+$/.test(searchValue)
    // if (!searchValue) {
    //   return
    // }
    // if (searchValue.length <= 2 || !checkRegex) {
    //   setTotal(-1)
    //   setPageNumber(0)
    //   setItemBanks([])
    // }
  }, [searchValue])

  const fetchData = useCallback(
    async (pageNumber: number, fullWidthKana?: string) => {
      try {
        setLoading(true)
        const data = await myPageApi.getBanks(configAPI, { pageNumber, fullWidthKana })
        setTotal(data?.metadata.total)
        if (data?.data) {
          if (pageNumber === 1) {
            setItemBanks(data.data)
          } else {
            setItemBanks((current) => [...current, ...data.data])
          }
          setPageNumber(pageNumber)
          setLoading(false)
        }
      } catch (error) {
        setLoading(true)
      }
    },
    [configAPI]
  )

  const handleLoadMore = () => {
    if (Math.ceil(total / 20) > pageNumber) {
      fetchData(pageNumber + 1, searchValue)
    }
  }

  const handleSearchValue = (searchValue?: string) => {
    if (!!searchValue) {
      const modifiedValue = searchValue.replace(/[ーーーー〜−–➖]/g, '－');
      fetchData(1, modifiedValue)
    }
  }

  return (
    <Stack direction="column" gap={2.5} flexGrow={1} pb={5}>
      <Grid container sx={{ boxShadow: '0 0 4px 0 rgba(0, 0, 0, 0.02)' }}>
        <Grid item xs={12}>
          <TitlePageMolecule title="他の金融機関を指定" />
        </Grid>
      </Grid>
      <Box paddingX={2.5} paddingBottom={1}>
        <SearchBank
          autoFocus={true}
          searchTitle="金融機関を検索"
          searchValue={searchValue}
          setSearchValue={setSearchValue}
          handleSearchValue={handleSearchValue}
        />
      </Box>
      <Box
        sx={{ visibility: total === -1 ? 'hidden' : 'visible' }}
        flexGrow={1}
        borderTop={'1px solid #f0f0f6'}
        position={'relative'}
      >
        {!itemBanks.length && <NotFoundBank />}
        <Box position={'absolute'} top={0} left={0} width={'100%'} height={'100%'}>
          <WrapperLazyLoad onEnd={handleLoadMore}>
            <ItemBanks itemBanks={itemBanks} handleClickItem={handleClickItem} />
          </WrapperLazyLoad>
        </Box>
      </Box>
      <Box paddingX={2.5}>
        <Button
          fullWidth
          variant="outlined"
          sx={{ borderColor: '#979797 !important', backgroundColor: '#ffffff', paddingY: '10px' }}
          onClick={handleCancelStep}
        >
          <Typography variant="caption" color={'#48485a'} fontWeight={500} fontSize={16} fontFamily={'HiraginoSans-W5'}>
            キャンセル
          </Typography>
        </Button>
      </Box>
    </Stack>
  )
}

export default Step2SearchTemplate
