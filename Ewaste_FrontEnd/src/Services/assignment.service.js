import axios from "axios";

const API_URL = "http://localhost:8080/api/assignments";

const getAllAssignments = () => {
    return axios.get(API_URL).then(response => response.data);
};

export default {
    getAllAssignments
};
