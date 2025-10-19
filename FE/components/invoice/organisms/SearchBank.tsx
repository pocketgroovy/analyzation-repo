import { Divider, Stack, Typography } from '@mui/material'
import { SearchInput } from '../molecules'

export type TSearchBankProps = {
  autoFocus?: boolean
  allowEmpty?: boolean
  searchTitle?: string
  searchValue: string
  placeholder?: string
  setSearchValue: (searchValue: string) => void
  onFocusInput?: () => void
  handleSearchValue?: (searchValue?: string) => void
  showButton?: boolean
}

const SearchBank = ({
  placeholder,
  autoFocus,
  allowEmpty,
  searchTitle,
  searchValue,
  setSearchValue,
  onFocusInput,
  handleSearchValue,
  showButton = true,
}: TSearchBankProps) => {
  return (
    <Stack flexDirection={'column'} gap={2.5}>
      <Typography variant="h3" fontSize={14} fontFamily={'HiraginoSans-W3'}>
        {searchTitle}
      </Typography>
      <Divider sx={{ borderColor: '#f0f0f6' }} />
      <Stack flexDirection={'column'} gap={1.5}>
        <Typography mx={0.5} fontSize={12} fontFamily={'HiraginoSans-W3'}>
          2文字以上で入力してください（全角カタカナまたは全角英数字）
        </Typography>
        <SearchInput
          autoFocus={autoFocus}
          allowEmpty={allowEmpty}
          searchValue={searchValue}
          setSearchValue={setSearchValue}
          onFocus={onFocusInput}
          handleSearchValue={handleSearchValue}
          placeholder={placeholder}
          showButton={showButton}
        />
      </Stack>
    </Stack>
  )
}

export default SearchBank
