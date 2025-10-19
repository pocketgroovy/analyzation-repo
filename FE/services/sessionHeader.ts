import { getCookie } from 'cookies-next';
const sessionHeader = () => {
  return {
    'XSRF-TOKEN': getCookie('XSRF-TOKEN'),
    // SESSION: getCookie('SESSION'),
  };
};

export default sessionHeader;
