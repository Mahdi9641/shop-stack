export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        brand: {
          50: '#eefcf7',
          100: '#d5f7ea',
          200: '#aef0d7',
          300: '#7be5c1',
          400: '#43d2a7',
          500: '#1fb388',
          600: '#13916f',
          700: '#10735b',
          800: '#0f5b4b',
          900: '#0d4a3e'
        }
      },
      boxShadow: {
        card: '0 8px 24px rgba(0,0,0,0.08)'
      },
      borderRadius: {
        xl: '1rem',
        '2xl': '1.25rem'
      }
    }
  },
  plugins: []
}
