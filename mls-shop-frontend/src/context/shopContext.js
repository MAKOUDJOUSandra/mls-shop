import { createContext, useContext } from 'react';

export const ShopContext = createContext(null);

/** Gives access to the selected customer and to the number of items of the cart. */
export const useShop = () => useContext(ShopContext);