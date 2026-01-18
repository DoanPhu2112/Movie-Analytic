<script setup lang="ts">
  const users = [
    { id: 1, name: 'Alice', totalRevenue: 5000, totalTickets: 150, totalShowtime: '20h' },
    { id: 2, name: 'Bob', totalRevenue: 3000, totalTickets: 100, totalShowtime: '15h' },
    { id: 3, name: 'Charlie', totalRevenue: 7000, totalTickets: 200, totalShowtime: '25h' },
  ]
</script>

<template>
  <table>
    <thead class="bg-black">
      <tr>
        <th>#</th>
        <th>Name</th>
        <th>Total Revenue</th>
        <th>Total Tickets</th>
        <th>Total Showtime</th>
      </tr>
    </thead>

    <tbody>
      <tr v-for="user in users" :key="user.id">
        <td>{{ user.id }}</td>
        <td>{{ user.name }}</td>
        <td>{{ user.totalRevenue }}</td>
        <td>{{ user.totalTickets }}</td>
        <td>{{ user.totalShowtime }}</td>
      </tr>
    </tbody>
  </table>
</template>
