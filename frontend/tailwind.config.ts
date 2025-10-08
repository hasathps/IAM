import type { Config } from 'tailwindcss'

const config: Config = {
  content: [
    './src/pages/**/*.{js,ts,jsx,tsx,mdx}',
    './src/components/**/*.{js,ts,jsx,tsx,mdx}',
    './src/app/**/*.{js,ts,jsx,tsx,mdx}',
  ],
  theme: {
    extend: {
      colors: {
        primary: {
          50: '#e8f8ff',
          100: '#d1f1ff',
          200: '#a3e3ff',
          300: '#75d5ff',
          400: '#47c7ff',
          500: '#32CBFF',
          600: '#00a3e0',
          700: '#007ab3',
          800: '#005280',
          900: '#002940',
        },
      },
    },
  },
  plugins: [],
}
export default config

