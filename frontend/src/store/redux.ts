import { configureStore } from "@reduxjs/toolkit";
import {
  useDispatch,
  useSelector,
  type TypedUseSelectorHook,
} from "react-redux";
import AccessTokenReducer from "./AccessTokenSlice";

export const store = configureStore({
  reducer: {
    AccessToken: AccessTokenReducer,
  },
});

export type RootState = ReturnType<typeof store.getState>;
export type UseTypedSelector = TypedUseSelectorHook<RootState>;
export type AppDispatch = typeof store.dispatch;
export const useAppDispatch: () => AppDispatch = useDispatch;
export const useAppSelector: UseTypedSelector = useSelector;
