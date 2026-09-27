import type { JwtPayload } from "@/lib/jwtPayloadDecoder";
import { createSlice } from "@reduxjs/toolkit";

export interface IAccessTokenState {
  accessToken: string | null;
  userInfo: JwtPayload | null;
}

// In this application access token is only stored in dynamic memory to solidify security. On the other hand refresh token is stored in httpOnly cookie to prevent XSS attacks. This means that when the user refreshes the page, the access token will be lost and the user will have to log in again. To prevent this, we can use the refresh token to get a new access token when the user refreshes the page. This is done by sending a request to the backend to get a new access token using the refresh token stored in the
// httpOnly cookie. The backend will then send a new access token in the response from endpoint `/users/refresh-token`,
// which we can store in dynamic memory again.
const AccessTokenSlice = createSlice({
  name: "AccessToken",
  initialState: {
    accessToken: null,
    userInfo: null,
  } as IAccessTokenState,
  reducers: {
    setAuthData: (
      state,
      action: {
        payload: { accessToken: string | null; userInfo: JwtPayload | null };
      },
    ) => {
      state.accessToken = action.payload.accessToken;
      state.userInfo = action.payload.userInfo;
    },
    clearAuthData: (state) => {
      state.accessToken = null;
      state.userInfo = null;
    },
  },
});

export const AccessTokenActions = AccessTokenSlice.actions;
export default AccessTokenSlice.reducer;
