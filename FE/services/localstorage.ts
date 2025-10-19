const CONTACT_APPOINTMENT_CAST = 'contact_appointment_cast';

const LocalStorage = {
  setContactAppointmentCast: (text: any) => {
    window.localStorage.setItem(CONTACT_APPOINTMENT_CAST, text);
  },
};

export default LocalStorage;
