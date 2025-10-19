import {
  FormControl,
  FormHelperText,
  IconButton,
  InputAdornment,
  OutlinedInput,
  Button,
  Typography,
} from '@mui/material'
import SearchIcon from '@mui/icons-material/Search'
import ClearIcon from '@mui/icons-material/Clear'
import { ChangeEvent, KeyboardEvent, useEffect, useMemo, useRef, useState } from 'react'

export type TSearchInputProps = {
  placeholder?: string
  autoFocus?: boolean
  allowEmpty?: boolean
  searchValue?: string
  setSearchValue?: (searchValue: string) => void
  onFocus?: () => void
  handleSearchValue?: (searchValue?: string) => void
  showButton?: boolean
}

const SearchInput = ({
  placeholder = '金融機関名から検索',
  autoFocus,
  allowEmpty,
  searchValue,
  setSearchValue,
  onFocus,
  handleSearchValue,
  showButton,
}: TSearchInputProps) => {
  const inputRef = useRef<HTMLInputElement>()
  const [error, setError] = useState<string>()

  const handleChangeValue = (e: ChangeEvent<HTMLInputElement>) => {
    const value = e.target.value
    setSearchValue?.(value)
    const check = value.split('').every((character) => {
      const code = character.charCodeAt(0)
      return (code >= 0x2000 && code <= 0xff60) || code >= 0xffa0
    })
    const checkRegex = /^[ぁ-ん]+$/.test(value)

    if (!value || value.length < 2 || !check || checkRegex) {
      setError('2文字以上で入力してください（全角カタカナまたは全角英数字）')
    } else {
      setError(undefined)
    }
    if (value.length == 0) setError('')
  }

  const keyPress = (e: KeyboardEvent<HTMLInputElement>) => {
    if (e.key === 'Enter' && !error) {
      handleSearchValue?.(searchValue)
    }
  }

  const handleClearValue = () => {
    setSearchValue?.('')
    setError('')
  }

  const styleInput = useMemo(() => {
    if (error) {
      return { bgcolor: '#feeeef !important' }
    }
    return {}
  }, [error])

  useEffect(() => {
    if (autoFocus && inputRef.current) {
      inputRef.current.focus()
    }
  }, [autoFocus])
  return (
    <>

      {
        showButton ?
          <div
            style={{
              display: 'flex',
              alignItems: 'center',
              paddingBottom: !!error ? 0 : 2.5,
              justifyContent: 'space-between',
            }}
          >
            <FormControl variant="filled" sx={{ width: '77%' }}>
              <OutlinedInput
                inputRef={inputRef}
                onFocus={onFocus}
                value={searchValue}
                onChange={handleChangeValue}
                size="small"
                className="invoice-search"
                placeholder={placeholder}
                sx={{
                  ...styleInput,
                  height: '50px',
                  '& .MuiOutlinedInput-notchedOutline': {
                    border: error ? '1px solid #e98687 !important' : '1px solid #999 !important', // Set border to 1px solid
                  },
                }}
                endAdornment={<InputAdornment position="end" sx={{ height: '50px' }} />}
              />
            </FormControl>
            <Button
              fullWidth
              variant="outlined"
              sx={{
                borderColor: '#fdb650',
                backgroundColor: '#fdb650',
                paddingY: 1.25,
                height: '50px',
                width: '20%',
                '&:hover': {
                  backgroundColor: '#fdb650',
                  borderColor: '#fdb650'
                },
              }}
              onClick={() => handleSearchValue?.(searchValue)}
            >
              <Typography variant="caption" color={'#ffffff'} fontWeight={500} fontSize={14} fontFamily={'HiraginoSans-W5'}>
                検索
              </Typography>
            </Button>
          </div>
          :
          <FormControl variant="filled" sx={{ paddingBottom: !!error ? 0 : 2.5 }}>
            <OutlinedInput
              inputRef={inputRef}
              onFocus={onFocus}
              value={searchValue}
              onChange={handleChangeValue}
              size="small"
              className="invoice-search"
              placeholder={placeholder}
              sx={styleInput}
              onKeyDown={keyPress}
              endAdornment={
                <InputAdornment position="end">
                  {!!searchValue ? (
                    <IconButton sx={{ backgroundColor: '#999999 !important', padding: '5px' }} onClick={handleClearValue}>
                      <ClearIcon sx={{ color: '#ffffff', fontSize: '14px' }} />
                    </IconButton>
                  ) : (
                    <SearchIcon fontSize="small" />
                  )}
                </InputAdornment>
              }
            />
          </FormControl>

      }



      <FormHelperText id="component-error-text" sx={{ color: '#da2647', fontFamily: 'HiraginoSans-W3' }}>
        {error}
      </FormHelperText>
    </>
  )
}

export default SearchInput
