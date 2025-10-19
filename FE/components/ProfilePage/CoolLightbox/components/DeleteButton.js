import { animated, useTransition } from "@react-spring/web";
import PropTypes from "prop-types";

const DeleteButton = ({ onClick }) => {
    const transitions = useTransition(true, {
        from: { opacity: 0 },
        enter: { opacity: 1 },
        leave: { opacity: 0 }
      });
  return transitions(
    (props, item) =>
      item && (
        <animated.div
          style={{
            ...props,
            zIndex: 999,
            textAlign: 'right'
          }}
        >
          <img style={{margin: '20px', cursor: 'pointer'}} onClick={onClick} src='/images/client/delete@2x.png' />
        </animated.div>
      )
  );
};

DeleteButton.propTypes = {
  position: PropTypes.oneOf(["left", "right"]).isRequired,
  onClick: PropTypes.func.isRequired,
};

export default DeleteButton;
