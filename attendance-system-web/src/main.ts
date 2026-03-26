import { createApp } from "vue";
import "./style.css";
import App from "./App.vue";
import { createPinia } from "pinia";
import router from "./router";
import SidebarIcon from "@/components/layout/SidebarIcon.vue";

const app = createApp(App);
app.use(createPinia());
app.use(router);
app.component("SidebarIcon", SidebarIcon);
app.mount("#app");
