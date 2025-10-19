import { Box, Button, Stack, Typography } from '@mui/material'
import { TitlePageMolecule, WrapperLazyLoad } from '../molecules'
import { ItemBrands, NotFoundBank, SearchBank } from '../organisms'
import { useCallback, useEffect, useMemo, useState } from 'react'
import { useRouter } from 'next/router'
import { TBranch } from '../organisms/ItemBrands'
import myPageApi from 'services/mypageResource'

export type TStep3TemplateProps = {
  configAPI: any
  defaultValue?: any
  handleCancelStep?: () => void
  handleNextStep?: (value?: any) => void
}

const Step3Template = ({ configAPI, defaultValue, handleCancelStep, handleNextStep }: TStep3TemplateProps) => {
  const [searchValue, setSearchValue] = useState<string>('')
  const [branches, setBranches] = useState<Array<TBranch>>([])
  const [pageNumber, setPageNumber] = useState<number>(0)
  const [total, setTotal] = useState<number>(-1)

  useEffect(() => {
    // if (!searchValue) {
    //   return
    // }
    // const check = searchValue.split('').every((character) => {
    //   const code = character.charCodeAt(0)
    //   return (code >= 0x2000 && code <= 0xff60) || code >= 0xffa0
    // })
    // const checkRegex = /^[ぁ-ん]+$/.test(searchValue)
    // if (!searchValue || searchValue.length <= 2 || !check || checkRegex) {
    //   setTotal(-1)
    //   setPageNumber(0)
    //   setBranches([])
    // }
  }, [searchValue])

  const handleClickItem = (item: TBranch) => {
    handleNextStep?.(item)
  }

  const initValue = useMemo(
    () =>
      defaultValue?.branchCode && defaultValue?.branchName
        ? {
            bankCode: defaultValue?.bankCode,
            bankName: defaultValue?.bankName,
            branchCode: defaultValue?.branchCode,
            branchName: defaultValue?.branchName,
          }
        : undefined,
    [defaultValue]
  )

  // useEffect(() => {
  //   if (initValue) {
  //     setTotal(1)
  //     setBranches([initValue])
  //   }
  // }, [initValue])
  const fetchData = useCallback(
    async (pageNumber: number, fullWidthKana?: string) => {
      if (!defaultValue?.bankCode) {
        return
      }
      try {
        const data = await myPageApi.getBranches(configAPI, {
          pageNumber,
          fullWidthKana,
          bankCode: defaultValue?.bankCode,
        })
        if (data?.status === 404) {
          setTotal(-1)
          setPageNumber(0)
          setBranches([])
          return
        }
        setTotal(data?.metadata.total)
        if (data?.data) {
          if (pageNumber === 1) {
            setBranches(data.data)
          } else {
            setBranches((current) => [...current, ...data.data])
          }
          setPageNumber(pageNumber)
        }
      } catch (error) {}
    },
    [configAPI, defaultValue?.bankCode]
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
    } else {
      fetchData(1)
    }
  }

  return (
    <Stack direction="column" gap={2.5} flexGrow={1} pb={5}>
      <Box flexGrow={0}>
        <TitlePageMolecule title="振込先の支店を指定" />
        {initValue && (
          <ItemBrands
            selectedItem={initValue}
            branches={[initValue]}
            handleClickItem={() => handleClickItem(initValue)}
          />
        )}
      </Box>
      <Box paddingX={2.5} paddingBottom={1}>
        <SearchBank
          searchTitle="支店を検索"
          searchValue={searchValue}
          setSearchValue={setSearchValue}
          handleSearchValue={handleSearchValue}
          allowEmpty
          autoFocus
          placeholder=""
        />
      </Box>
      <Box
        flexGrow={1}
        borderTop={'1px solid #f0f0f6'}
        position={'relative'}
        sx={{ visibility: total === -1 ? 'hidden' : 'visible' }}
        minHeight={(branches.length < 3 ? branches.length : 3) * 80}
      >
        {!branches.length && (
          <NotFoundBank
            title="該当する金融機関の支店はありません"
            description="別のキーワードで再度検索してください。"
          />
        )}
        <Box position={'absolute'} top={0} left={0} width={'100%'} height={'100%'}>
          <WrapperLazyLoad onEnd={handleLoadMore}>
            <ItemBrands branches={branches} handleClickItem={handleClickItem} />
          </WrapperLazyLoad>
        </Box>
      </Box>
      <Box paddingX={2.5}>
        <Button
          fullWidth
          variant="outlined"
          sx={{ borderColor: '#979797 !important', backgroundColor: '#ffffff', paddingY: 1.75 }}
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

export default Step3Template
