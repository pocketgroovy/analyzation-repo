import styled from "styled-components";

export default styled.button`
    color: aliceblue;
  z-index: 10;
  background: none;
  border-style: none;
  font-size: 50px;
  cursor: pointer;
  padding: 0;
  margin: 0;
  transition: color 0.2s linear;
  :hover {
    color: aquamarine;
  }
  :focus {
    outline: none;
    color: aquamarine;
  }
`;
