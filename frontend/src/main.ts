import { createApp } from 'vue'
import { createPinia } from 'pinia'
import PrimeVue from 'primevue/config'
import ToastService from 'primevue/toastservice'
import ConfirmationService from 'primevue/confirmationservice'
import Tooltip from 'primevue/tooltip'
import Aura from '@primevue/themes/aura'
import { definePreset } from '@primevue/themes'
import router from './router'
import i18n from './i18n'
import App from './App.vue'
import 'primeicons/primeicons.css'
import './style.css'

const SchnitzelTourneyPreset = definePreset(Aura, {
  primitive: {
    borderRadius: {
      none: '0',
      xs: '4px',
      sm: '6px',
      md: '8px',
      lg: '10px',
      xl: '14px',
    },
  },
  components: {
    datatable: {
      colorScheme: {
        dark: {
          root: {
            borderColor: '#333333',
          },
          row: {
            background: '#1C1C1C',
            hoverBackground: '#242424',
            stripedBackground: '#1A1A1A',
          },
          bodyCell: {
            borderColor: '#2A2A2A',
          },
        },
      },
      headerCell: {
        background: '#141414',
        borderColor: '#333333',
      },
    },
    chip: {
      colorScheme: {
        dark: {
          root: {
            background: 'rgba(250, 204, 21, 0.15)',
            color: '#FACC15',
          },
        },
      },
    },
    multiselect: {
      colorScheme: {
        dark: {
          root: {
            background: '#242424',
            borderColor: '#444444',
            color: '#F5F5F5',
          },
          chip: {
            borderRadius: '9999px',
          },
        },
      },
      overlay: {
        background: '#1C1C1C',
        borderColor: '#444444',
        shadow: '0 10px 40px rgba(0, 0, 0, 0.6)',
      },
    },
    select: {
      overlay: {
        background: '#1C1C1C',
        borderColor: '#444444',
        shadow: '0 10px 40px rgba(0, 0, 0, 0.6)',
      },
    },
    autocomplete: {
      overlay: {
        background: '#1C1C1C',
        borderColor: '#444444',
        shadow: '0 10px 40px rgba(0, 0, 0, 0.6)',
      },
    },
    dialog: {
      colorScheme: {
        dark: {
          root: {
            background: '#1C1C1C',
            borderColor: '#333333',
          },
        },
      },
    },
  },
  semantic: {
    primary: {
      50: '{yellow.50}',
      100: '{yellow.100}',
      200: '{yellow.200}',
      300: '{yellow.300}',
      400: '{yellow.400}',
      500: '{yellow.500}',
      600: '{yellow.600}',
      700: '{yellow.700}',
      800: '{yellow.800}',
      900: '{yellow.900}',
      950: '{yellow.950}',
    },
    colorScheme: {
      dark: {
        surface: {
          0: '#0A0A0A',
          50: '#141414',
          100: '#1C1C1C',
          200: '#242424',
          300: '#333333',
          400: '#525252',
          500: '#737373',
          600: '#A3A3A3',
          700: '#D4D4D4',
          800: '#E5E5E5',
          900: '#F5F5F5',
          950: '#FAFAFA',
        },
        primary: {
          color: '{yellow.400}',
          contrastColor: '#0A0A0A',
          hoverColor: '{yellow.500}',
          activeColor: '{yellow.600}',
        },
        highlight: {
          background: 'rgba(250, 204, 21, 0.15)',
          focusBackground: 'rgba(250, 204, 21, 0.25)',
          color: '{yellow.400}',
          focusColor: '{yellow.400}',
        },
        content: {
          background: '#1C1C1C',
          hoverBackground: '#242424',
          borderColor: '#333333',
          color: '#F5F5F5',
          hoverColor: '{yellow.400}',
        },
        formField: {
          background: '#242424',
          disabledBackground: '#1A1A1A',
          filledBackground: '#242424',
          borderColor: '#444444',
          hoverBorderColor: '#525252',
          focusBorderColor: '{yellow.400}',
          color: '#F5F5F5',
          disabledColor: '#737373',
          placeholderColor: '#737373',
          floatLabelColor: '#A3A3A3',
          floatLabelFocusColor: '{yellow.400}',
        },
      },
    },
  },
})

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.use(i18n)
app.use(PrimeVue, {
  theme: {
    preset: SchnitzelTourneyPreset,
    options: {
      darkModeSelector: ':root',
      cssLayer: {
        name: 'primevue',
        order: 'tailwind-base, primevue, tailwind-utilities',
      },
    },
  },
})
app.use(ToastService)
app.use(ConfirmationService)
app.directive('tooltip', Tooltip)
app.mount('#app')
