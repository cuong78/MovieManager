import React, { useEffect, useState } from "react";
// import TransactionFilterForm from "./TransactionFilterForm";
import TransactionTable from "./TransactionTable";
import { useTransaction } from "../../hooks/index.ts";
import { TransactionSearchRequest } from "../../interfaces/index.ts";

const TransactionManageList: React.FC = () => {
  const {
    transactions,
    isLoading,
    totalPages,
    currentPage,
    searchTransactions,
  } = useTransaction();

  const [page, setPage] = useState(1);

  useEffect(() => {
    // whenever page changes, re-run last search
    handleSearch(lastRequest);
    // eslint-disable-next-line
  }, [page]);

  const [lastRequest, setLastRequest] = useState<TransactionSearchRequest>({});

  const handleSearch = async (req?: TransactionSearchRequest) => {
    const r = req ?? lastRequest;
    setLastRequest(r);
    await searchTransactions(r, page - 1, 10);
  };

  return (
    <>
      {/* <TransactionFilterForm
        onSearch={(req) => {
          setPage(1);
          handleSearch(req);
        }}
      /> */}
      <TransactionTable
        data={transactions}
        loading={isLoading}
        page={currentPage}
        pageCount={totalPages}
        onPageChange={setPage}
      />
    </>
  );
};

export default TransactionManageList;
