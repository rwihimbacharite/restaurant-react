import React, { useState } from 'react'
import { Link, useParams } from 'react-router-dom'

const MENU = {
  starters: [
    { name: 'Burrata & Heirloom Tomato', desc: 'Fresh burrata, roasted cherry tomatoes, basil oil, sea salt', price: '$16', img: 'https://images.unsplash.com/photo-1608897013039-887f21d8c804?w=400&q=80' },
    { name: 'Seared Scallops', desc: 'Pan-seared scallops, cauliflower purée, crispy capers, lemon butter', price: '$22', img: 'https://images.unsplash.com/photo-1559742811-822873691df8?w=400&q=80' },
    { name: 'Mushroom Arancini', desc: 'Truffle risotto balls, parmesan, wild mushroom ragù', price: '$14', img: 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=400&q=80' },
    { name: 'Charcuterie Board', desc: 'Cured meats, artisan cheeses, pickles, house-made bread', price: '$28', img: 'https://images.unsplash.com/photo-1544025162-d76694265947?w=400&q=80' },
  ],
  mains: [
    { name: 'Dry-Aged Ribeye', desc: '300g 28-day aged ribeye, bone marrow butter, roasted garlic, fries', price: '$58', img: 'https://images.unsplash.com/photo-1558030006-450675393462?w=400&q=80' },
    { name: 'Pan-Roasted Salmon', desc: 'Atlantic salmon, pea purée, asparagus, dill cream sauce', price: '$38', img: 'https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=400&q=80' },
    { name: 'Wild Mushroom Risotto', desc: 'Arborio rice, porcini, truffle oil, aged parmesan (V)', price: '$32', img: 'https://images.unsplash.com/photo-1476124369491-e7addf5db371?w=400&q=80' },
    { name: 'Duck Confit', desc: 'Slow-cooked duck leg, cherry jus, dauphinoise potato, green beans', price: '$44', img: 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=400&q=80' },
  ],
  desserts: [
    { name: 'Chocolate Fondant', desc: 'Warm dark chocolate cake, vanilla bean ice cream, salted caramel', price: '$14', img: 'https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=400&q=80' },
    { name: 'Crème Brûlée', desc: 'Classic vanilla custard, caramelised sugar, fresh berries', price: '$12', img: 'https://images.unsplash.com/photo-1470124182917-cc6e71b22ecc?w=400&q=80' },
    { name: 'Lemon Tart', desc: 'Tangy lemon curd, buttery pastry, Italian meringue', price: '$13', img: 'https://images.unsplash.com/photo-1519915028121-7d3463d20b13?w=400&q=80' },
    { name: 'Cheese Selection', desc: 'Three artisan cheeses, quince paste, crackers, grapes', price: '$18', img: 'https://images.unsplash.com/photo-1452195100486-9cc805987862?w=400&q=80' },
  ],
  drinks: [
    { name: 'House Red Wine', desc: 'Malbec, Mendoza, Argentina — glass / bottle', price: '$12 / $48', img: 'https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?w=400&q=80' },
    { name: 'House White Wine', desc: 'Sauvignon Blanc, Marlborough, NZ — glass / bottle', price: '$12 / $48', img: 'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400&q=80' },
    { name: 'Signature Cocktails', desc: "Ask your server for today's seasonal cocktail menu", price: '$16', img: 'https://images.unsplash.com/photo-1551538827-9c037cb4f32a?w=400&q=80' },
    { name: 'Non-Alcoholic', desc: 'Sparkling water, fresh juices, house-made lemonade, coffee', price: '$5–$8', img: 'https://images.unsplash.com/photo-1544145945-f90425340c7e?w=400&q=80' },
  ],
}

const TAB_ICONS = { starters: '🥗', mains: '🍽', desserts: '🍮', drinks: '🍷' }

export const RESTAURANT_INFO = {
  'the-reserve':   { name: 'The Reserve',    cuisine: 'Fine Dining',   hero: 'https://images.unsplash.com/photo-1414235077428-338989a2e8c0?w=1200&q=80' },
  'ember-oak':     { name: 'Ember & Oak',    cuisine: 'Steakhouse',    hero: 'https://images.unsplash.com/photo-1544025162-d76694265947?w=1200&q=80' },
  'saffron-garden':{ name: 'Saffron Garden', cuisine: 'Indian Fusion', hero: 'https://images.unsplash.com/photo-1585937421612-70a008356fbe?w=1200&q=80' },
  'la-maison':     { name: 'La Maison',      cuisine: 'French Bistro', hero: 'https://images.unsplash.com/photo-1550966871-3ed3cdb5ed0c?w=1200&q=80' },
  'sakura-table':  { name: 'Sakura Table',   cuisine: 'Japanese',      hero: 'https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=1200&q=80' },
  'coastal-catch': { name: 'Coastal Catch',  cuisine: 'Seafood',       hero: 'https://images.unsplash.com/photo-1559339352-11d035aa65de?w=1200&q=80' },
}

export const MENUS = {
  'the-reserve': {
    starters: [
      { name: 'Burrata & Heirloom Tomato', desc: 'Fresh burrata, roasted cherry tomatoes, basil oil, sea salt', price: '$16', img: 'https://images.unsplash.com/photo-1608897013039-887f21d8c804?w=400&q=80' },
      { name: 'Seared Scallops', desc: 'Pan-seared scallops, cauliflower purée, crispy capers, lemon butter', price: '$22', img: 'https://images.unsplash.com/photo-1559742811-822873691df8?w=400&q=80' },
      { name: 'Mushroom Arancini', desc: 'Truffle risotto balls, parmesan, wild mushroom ragù', price: '$14', img: 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=400&q=80' },
      { name: 'Charcuterie Board', desc: 'Cured meats, artisan cheeses, pickles, house-made bread', price: '$28', img: 'https://images.unsplash.com/photo-1544025162-d76694265947?w=400&q=80' },
    ],
    mains: [
      { name: 'Dry-Aged Ribeye', desc: '300g 28-day aged ribeye, bone marrow butter, roasted garlic, fries', price: '$58', img: 'https://images.unsplash.com/photo-1558030006-450675393462?w=400&q=80' },
      { name: 'Pan-Roasted Salmon', desc: 'Atlantic salmon, pea purée, asparagus, dill cream sauce', price: '$38', img: 'https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=400&q=80' },
      { name: 'Wild Mushroom Risotto', desc: 'Arborio rice, porcini, truffle oil, aged parmesan (V)', price: '$32', img: 'https://images.unsplash.com/photo-1476124369491-e7addf5db371?w=400&q=80' },
      { name: 'Duck Confit', desc: 'Slow-cooked duck leg, cherry jus, dauphinoise potato, green beans', price: '$44', img: 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=400&q=80' },
    ],
    desserts: [
      { name: 'Chocolate Fondant', desc: 'Warm dark chocolate cake, vanilla bean ice cream, salted caramel', price: '$14', img: 'https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=400&q=80' },
      { name: 'Crème Brûlée', desc: 'Classic vanilla custard, caramelised sugar, fresh berries', price: '$12', img: 'https://images.unsplash.com/photo-1470124182917-cc6e71b22ecc?w=400&q=80' },
      { name: 'Lemon Tart', desc: 'Tangy lemon curd, buttery pastry, Italian meringue', price: '$13', img: 'https://images.unsplash.com/photo-1519915028121-7d3463d20b13?w=400&q=80' },
      { name: 'Cheese Selection', desc: 'Three artisan cheeses, quince paste, crackers, grapes', price: '$18', img: 'https://images.unsplash.com/photo-1452195100486-9cc805987862?w=400&q=80' },
    ],
    drinks: [
      { name: 'House Red Wine', desc: 'Malbec, Mendoza, Argentina', price: '$12 / $48', img: 'https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?w=400&q=80' },
      { name: 'House White Wine', desc: 'Sauvignon Blanc, Marlborough, NZ', price: '$12 / $48', img: 'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400&q=80' },
      { name: 'Signature Cocktails', desc: "Seasonal cocktail menu, ask your server", price: '$16', img: 'https://images.unsplash.com/photo-1551538827-9c037cb4f32a?w=400&q=80' },
      { name: 'Non-Alcoholic', desc: 'Sparkling water, fresh juices, lemonade, coffee', price: '$5–$8', img: 'https://images.unsplash.com/photo-1544145945-f90425340c7e?w=400&q=80' },
    ],
  },
  'ember-oak': {
    starters: [
      { name: 'Bone Marrow Toast', desc: 'Roasted bone marrow, sourdough, chimichurri, pickled shallots', price: '$18', img: 'https://images.unsplash.com/photo-1544025162-d76694265947?w=400&q=80' },
      { name: 'Beef Tartare', desc: 'Hand-cut fillet, capers, cornichons, egg yolk, toasted brioche', price: '$24', img: 'https://images.unsplash.com/photo-1558030006-450675393462?w=400&q=80' },
      { name: 'Smoked Brisket Sliders', desc: 'Mini brioche buns, 12-hour smoked brisket, slaw, BBQ sauce', price: '$16', img: 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400&q=80' },
      { name: 'Grilled Halloumi', desc: 'Charred halloumi, roasted peppers, olive tapenade, rocket', price: '$14', img: 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=400&q=80' },
    ],
    mains: [
      { name: 'Tomahawk Steak', desc: '1kg tomahawk, open-fire grilled, truffle butter, triple-cooked chips', price: '$95', img: 'https://images.unsplash.com/photo-1558030006-450675393462?w=400&q=80' },
      { name: 'Wagyu Burger', desc: 'Wagyu beef patty, aged cheddar, caramelised onion, house sauce', price: '$32', img: 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400&q=80' },
      { name: 'Rack of Lamb', desc: 'Herb-crusted rack, rosemary jus, roasted root vegetables', price: '$52', img: 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=400&q=80' },
      { name: 'Smoked Cauliflower Steak', desc: 'Whole roasted cauliflower, romesco, hazelnuts, herbs (V)', price: '$28', img: 'https://images.unsplash.com/photo-1476124369491-e7addf5db371?w=400&q=80' },
    ],
    desserts: [
      { name: 'Sticky Toffee Pudding', desc: 'Warm date sponge, toffee sauce, clotted cream', price: '$12', img: 'https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=400&q=80' },
      { name: 'Bourbon Pecan Pie', desc: 'Buttery pastry, bourbon-glazed pecans, vanilla ice cream', price: '$13', img: 'https://images.unsplash.com/photo-1519915028121-7d3463d20b13?w=400&q=80' },
    ],
    drinks: [
      { name: 'Craft Ales', desc: 'Rotating selection of local craft beers on tap', price: '$8', img: 'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400&q=80' },
      { name: 'Whisky Flight', desc: 'Three premium single malts, tasting notes provided', price: '$28', img: 'https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?w=400&q=80' },
      { name: 'Smoky Old Fashioned', desc: 'Bourbon, smoked maple syrup, bitters, orange peel', price: '$16', img: 'https://images.unsplash.com/photo-1551538827-9c037cb4f32a?w=400&q=80' },
    ],
  },
  'saffron-garden': {
    starters: [
      { name: 'Samosa Chaat', desc: 'Crispy samosas, chickpea curry, tamarind chutney, yoghurt', price: '$12', img: 'https://images.unsplash.com/photo-1585937421612-70a008356fbe?w=400&q=80' },
      { name: 'Tandoori Prawns', desc: 'Tiger prawns, tandoor-roasted, mint chutney, pickled onion', price: '$18', img: 'https://images.unsplash.com/photo-1559742811-822873691df8?w=400&q=80' },
      { name: 'Paneer Tikka', desc: 'Marinated cottage cheese, peppers, onion, chaat masala (V)', price: '$14', img: 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=400&q=80' },
      { name: 'Lamb Seekh Kebab', desc: 'Spiced minced lamb, coriander, green chilli, raita', price: '$16', img: 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=400&q=80' },
    ],
    mains: [
      { name: 'Butter Chicken', desc: 'Slow-cooked chicken, rich tomato-cream sauce, naan', price: '$26', img: 'https://images.unsplash.com/photo-1585937421612-70a008356fbe?w=400&q=80' },
      { name: 'Lamb Rogan Josh', desc: 'Slow-braised lamb, Kashmiri spices, saffron rice', price: '$30', img: 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=400&q=80' },
      { name: 'Dal Makhani', desc: 'Black lentils, butter, cream, overnight slow-cooked (V)', price: '$22', img: 'https://images.unsplash.com/photo-1476124369491-e7addf5db371?w=400&q=80' },
      { name: 'Prawn Masala', desc: 'King prawns, coastal spice blend, coconut milk, steamed rice', price: '$34', img: 'https://images.unsplash.com/photo-1559742811-822873691df8?w=400&q=80' },
    ],
    desserts: [
      { name: 'Gulab Jamun', desc: 'Soft milk dumplings, rose syrup, pistachio, vanilla ice cream', price: '$10', img: 'https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=400&q=80' },
      { name: 'Mango Kulfi', desc: 'Traditional Indian ice cream, Alphonso mango, cardamom', price: '$9', img: 'https://images.unsplash.com/photo-1470124182917-cc6e71b22ecc?w=400&q=80' },
    ],
    drinks: [
      { name: 'Mango Lassi', desc: 'Chilled yoghurt, Alphonso mango, cardamom', price: '$7', img: 'https://images.unsplash.com/photo-1544145945-f90425340c7e?w=400&q=80' },
      { name: 'Masala Chai', desc: 'Spiced tea, ginger, cardamom, cinnamon, steamed milk', price: '$5', img: 'https://images.unsplash.com/photo-1551538827-9c037cb4f32a?w=400&q=80' },
      { name: 'Indian Pale Ale', desc: 'Craft IPA brewed with coriander and cumin', price: '$9', img: 'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400&q=80' },
    ],
  },
  'la-maison': {
    starters: [
      { name: 'French Onion Soup', desc: 'Slow-caramelised onions, beef broth, gruyère crouton', price: '$14', img: 'https://images.unsplash.com/photo-1608897013039-887f21d8c804?w=400&q=80' },
      { name: 'Escargots de Bourgogne', desc: 'Burgundy snails, garlic-parsley butter, toasted baguette', price: '$18', img: 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=400&q=80' },
      { name: 'Foie Gras Torchon', desc: 'Silky foie gras, brioche, fig jam, Sauternes gel', price: '$26', img: 'https://images.unsplash.com/photo-1544025162-d76694265947?w=400&q=80' },
      { name: 'Salade Niçoise', desc: 'Tuna, green beans, olives, egg, anchovy dressing', price: '$16', img: 'https://images.unsplash.com/photo-1476124369491-e7addf5db371?w=400&q=80' },
    ],
    mains: [
      { name: 'Boeuf Bourguignon', desc: 'Slow-braised beef, red wine, lardons, mushrooms, pearl onions', price: '$42', img: 'https://images.unsplash.com/photo-1558030006-450675393462?w=400&q=80' },
      { name: 'Sole Meunière', desc: 'Dover sole, brown butter, lemon, capers, parsley', price: '$48', img: 'https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=400&q=80' },
      { name: 'Coq au Vin', desc: 'Free-range chicken, Burgundy wine, mushrooms, thyme', price: '$36', img: 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=400&q=80' },
      { name: 'Ratatouille Tart', desc: 'Provencal vegetables, goat cheese, herb oil, salad (V)', price: '$28', img: 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=400&q=80' },
    ],
    desserts: [
      { name: 'Tarte Tatin', desc: 'Caramelised apple tart, crème fraîche, calvados', price: '$13', img: 'https://images.unsplash.com/photo-1519915028121-7d3463d20b13?w=400&q=80' },
      { name: 'Île Flottante', desc: 'Poached meringue, crème anglaise, praline, caramel', price: '$11', img: 'https://images.unsplash.com/photo-1470124182917-cc6e71b22ecc?w=400&q=80' },
      { name: 'Profiteroles', desc: 'Choux pastry, vanilla cream, warm chocolate sauce', price: '$12', img: 'https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=400&q=80' },
    ],
    drinks: [
      { name: 'Bordeaux Rouge', desc: 'Château Margaux style, full-bodied, glass / bottle', price: '$16 / $65', img: 'https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?w=400&q=80' },
      { name: 'Champagne', desc: 'Brut NV, toasty brioche notes, glass / bottle', price: '$18 / $75', img: 'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400&q=80' },
      { name: 'Kir Royale', desc: 'Champagne, blackcurrant crème de cassis', price: '$14', img: 'https://images.unsplash.com/photo-1551538827-9c037cb4f32a?w=400&q=80' },
    ],
  },
  'sakura-table': {
    starters: [
      { name: 'Edamame', desc: 'Steamed soybeans, sea salt, chilli flakes', price: '$6', img: 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=400&q=80' },
      { name: 'Gyoza', desc: 'Pan-fried pork & cabbage dumplings, ponzu dipping sauce', price: '$12', img: 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=400&q=80' },
      { name: 'Tuna Tataki', desc: 'Seared yellowfin tuna, yuzu dressing, micro herbs, sesame', price: '$18', img: 'https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=400&q=80' },
      { name: 'Miso Soup', desc: 'White miso, silken tofu, wakame, spring onion', price: '$7', img: 'https://images.unsplash.com/photo-1608897013039-887f21d8c804?w=400&q=80' },
    ],
    mains: [
      { name: 'Omakase Sushi (8 pcs)', desc: 'Chef’s selection of nigiri, seasonal fish, wasabi, pickled ginger', price: '$55', img: 'https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=400&q=80' },
      { name: 'Tonkotsu Ramen', desc: 'Rich pork bone broth, chashu, soft egg, nori, bamboo shoots', price: '$22', img: 'https://images.unsplash.com/photo-1476124369491-e7addf5db371?w=400&q=80' },
      { name: 'Teriyaki Salmon', desc: 'Glazed salmon fillet, steamed rice, pickled cucumber, miso', price: '$28', img: 'https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=400&q=80' },
      { name: 'Katsu Curry', desc: 'Panko chicken cutlet, Japanese curry sauce, steamed rice, pickles', price: '$24', img: 'https://images.unsplash.com/photo-1585937421612-70a008356fbe?w=400&q=80' },
    ],
    desserts: [
      { name: 'Matcha Ice Cream', desc: 'Ceremonial grade matcha, red bean paste, mochi', price: '$9', img: 'https://images.unsplash.com/photo-1470124182917-cc6e71b22ecc?w=400&q=80' },
      { name: 'Dorayaki', desc: 'Fluffy pancakes, sweet red bean filling, whipped cream', price: '$10', img: 'https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=400&q=80' },
    ],
    drinks: [
      { name: 'Sake Flight', desc: 'Three premium sakes, dry to sweet, tasting notes', price: '$22', img: 'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400&q=80' },
      { name: 'Japanese Whisky', desc: 'Suntory Toki, highball style, soda, lemon', price: '$14', img: 'https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?w=400&q=80' },
      { name: 'Matcha Latte', desc: 'Ceremonial matcha, steamed oat milk, honey', price: '$7', img: 'https://images.unsplash.com/photo-1544145945-f90425340c7e?w=400&q=80' },
    ],
  },
  'coastal-catch': {
    starters: [
      { name: 'Oysters (6 pcs)', desc: 'Fresh Pacific oysters, mignonette, lemon, Tabasco', price: '$22', img: 'https://images.unsplash.com/photo-1559339352-11d035aa65de?w=400&q=80' },
      { name: 'Prawn Cocktail', desc: 'Tiger prawns, Marie Rose sauce, avocado, iceberg', price: '$16', img: 'https://images.unsplash.com/photo-1559742811-822873691df8?w=400&q=80' },
      { name: 'Crab Cakes', desc: 'Dungeness crab, Old Bay seasoning, remoulade, lemon', price: '$18', img: 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=400&q=80' },
      { name: 'Clam Chowder', desc: 'New England style, smoked bacon, sourdough bread bowl', price: '$14', img: 'https://images.unsplash.com/photo-1608897013039-887f21d8c804?w=400&q=80' },
    ],
    mains: [
      { name: 'Whole Grilled Sea Bass', desc: 'Line-caught sea bass, herb butter, roasted fennel, lemon', price: '$44', img: 'https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=400&q=80' },
      { name: 'Lobster Thermidor', desc: 'Half lobster, cream sauce, gruyère, fries, salad', price: '$68', img: 'https://images.unsplash.com/photo-1559339352-11d035aa65de?w=400&q=80' },
      { name: 'Fish & Chips', desc: 'Beer-battered cod, triple-cooked chips, mushy peas, tartare', price: '$26', img: 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=400&q=80' },
      { name: 'Seafood Linguine', desc: 'Clams, mussels, prawns, white wine, garlic, chilli, parsley', price: '$34', img: 'https://images.unsplash.com/photo-1476124369491-e7addf5db371?w=400&q=80' },
    ],
    desserts: [
      { name: 'Key Lime Pie', desc: 'Tangy lime curd, graham cracker crust, whipped cream', price: '$11', img: 'https://images.unsplash.com/photo-1519915028121-7d3463d20b13?w=400&q=80' },
      { name: 'Coconut Panna Cotta', desc: 'Silky coconut cream, mango coulis, toasted coconut', price: '$10', img: 'https://images.unsplash.com/photo-1470124182917-cc6e71b22ecc?w=400&q=80' },
    ],
    drinks: [
      { name: 'Crisp White Wine', desc: 'Albarino, Rias Baixas — pairs perfectly with seafood', price: '$13 / $52', img: 'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400&q=80' },
      { name: 'Coastal Spritz', desc: 'Aperol, prosecco, soda, orange, sea salt rim', price: '$14', img: 'https://images.unsplash.com/photo-1551538827-9c037cb4f32a?w=400&q=80' },
      { name: 'Craft Lager', desc: 'Light, crisp lager brewed locally', price: '$7', img: 'https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?w=400&q=80' },
    ],
  },
}

export default function MenuPage() {
  const { restaurantId } = useParams()
  const [cat, setCat] = useState('starters')

  // No restaurant selected — show picker
  if (!restaurantId || !MENUS[restaurantId]) {
    return (
      <>
        <div className="page-hero" style={{ position: 'relative', overflow: 'hidden' }}>
          <img src="https://images.unsplash.com/photo-1414235077428-338989a2e8c0?w=1200&q=80" alt="" style={{ position: 'absolute', inset: 0, width: '100%', height: '100%', objectFit: 'cover', opacity: 0.3 }} />
          <div style={{ position: 'relative' }}><h1>Our Menus</h1><p>Choose a restaurant to explore its menu.</p></div>
        </div>
        <main className="container">
          <div className="restaurants-grid" style={{ marginTop: '2rem' }}>
            {Object.entries(RESTAURANT_INFO).map(([id, info]) => (
              <Link key={id} to={`/menu/${id}`} style={{ textDecoration: 'none' }}>
                <div className="restaurant-card">
                  <img src={info.hero} alt={info.name} loading="lazy" />
                  <div className="restaurant-card-body">
                    <div className="cuisine">{info.cuisine}</div>
                    <h3>{info.name}</h3>
                    <p style={{ color: '#c0392b', fontWeight: 600, fontSize: '0.85rem' }}>View Menu →</p>
                  </div>
                </div>
              </Link>
            ))}
          </div>
        </main>
      </>
    )
  }

  const info = RESTAURANT_INFO[restaurantId]
  const menu = MENUS[restaurantId]
  const categories = Object.keys(menu)
  const activeCat = categories.includes(cat) ? cat : categories[0]

  return (
    <>
      <div className="page-hero" style={{ position: 'relative', overflow: 'hidden' }}>
        <img src={info.hero} alt="" style={{ position: 'absolute', inset: 0, width: '100%', height: '100%', objectFit: 'cover', opacity: 0.3 }} />
        <div style={{ position: 'relative' }}>
          <p style={{ opacity: 0.8, marginBottom: '0.25rem', fontSize: '0.9rem', textTransform: 'uppercase', letterSpacing: '1px' }}>{info.cuisine}</p>
          <h1>{info.name}</h1>
          <p>Seasonal ingredients, crafted with care.</p>
        </div>
      </div>
      <main className="container">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem', flexWrap: 'wrap', gap: '0.5rem' }}>
          <Link to="/menu" style={{ color: '#922b21', fontSize: '0.9rem', textDecoration: 'none' }}>← All Restaurants</Link>
          <Link to={`/reserve/${restaurantId}`} className="btn btn-sm">Book a Table</Link>
        </div>
        <div className="menu-tabs">
          {categories.map(k => (
            <button key={k} className={`menu-tab ${activeCat === k ? 'active' : ''}`} onClick={() => setCat(k)}>
              {TAB_ICONS[k] || '🍽'} {k.charAt(0).toUpperCase() + k.slice(1)}
            </button>
          ))}
        </div>
        <div className="menu-cards-grid">
          {menu[activeCat].map(item => (
            <div className="menu-card" key={item.name}>
              <img src={item.img} alt={item.name} loading="lazy" />
              <div className="menu-card-body">
                <h3>{item.name}</h3>
                <p>{item.desc}</p>
                <span className="menu-price">{item.price}</span>
              </div>
            </div>
          ))}
        </div>
        <div className="card" style={{ textAlign: 'center' }}>
          <p>Menu changes seasonally. Please inform us of any dietary requirements when booking.</p>
          <Link to={`/reserve/${restaurantId}`} className="btn" style={{ marginTop: '1rem', display: 'inline-block' }}>Reserve a Table</Link>
        </div>
      </main>
    </>
  )
}
