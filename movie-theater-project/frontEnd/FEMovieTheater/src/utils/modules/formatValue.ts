export const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString("vi-VN");
  };

export const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND",
    }).format(amount);
  };

  export  const formatDuration = (runningTime: string) => {
    const minutes = parseInt(runningTime);
    return `${Math.floor(minutes / 60)}h ${minutes % 60}m`;
  };