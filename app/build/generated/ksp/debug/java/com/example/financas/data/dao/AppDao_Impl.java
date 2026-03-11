package com.example.financas.data.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.financas.data.entity.FixedExpense;
import com.example.financas.data.entity.Income;
import com.example.financas.data.entity.ProcessedMonth;
import com.example.financas.data.entity.VariableExpense;
import java.lang.Boolean;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDao_Impl implements AppDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<FixedExpense> __insertionAdapterOfFixedExpense;

  private final EntityInsertionAdapter<VariableExpense> __insertionAdapterOfVariableExpense;

  private final EntityInsertionAdapter<Income> __insertionAdapterOfIncome;

  private final EntityInsertionAdapter<ProcessedMonth> __insertionAdapterOfProcessedMonth;

  private final EntityDeletionOrUpdateAdapter<FixedExpense> __deletionAdapterOfFixedExpense;

  private final EntityDeletionOrUpdateAdapter<VariableExpense> __deletionAdapterOfVariableExpense;

  private final EntityDeletionOrUpdateAdapter<Income> __deletionAdapterOfIncome;

  private final EntityDeletionOrUpdateAdapter<FixedExpense> __updateAdapterOfFixedExpense;

  private final EntityDeletionOrUpdateAdapter<VariableExpense> __updateAdapterOfVariableExpense;

  private final EntityDeletionOrUpdateAdapter<Income> __updateAdapterOfIncome;

  private final SharedSQLiteStatement __preparedStmtOfDeleteFutureFixedExpenses;

  private final SharedSQLiteStatement __preparedStmtOfDeleteFutureIncomes;

  public AppDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfFixedExpense = new EntityInsertionAdapter<FixedExpense>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `fixed_expenses` (`id`,`name`,`amount`,`dueDate`,`isPaid`,`referenceMonth`,`referenceYear`,`isRecurring`,`recurrenceFrequency`,`recurrenceEndDate`,`installmentInfo`,`totalInstallments`,`currentInstallment`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FixedExpense entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindDouble(3, entity.getAmount());
        statement.bindLong(4, entity.getDueDate());
        final int _tmp = entity.isPaid() ? 1 : 0;
        statement.bindLong(5, _tmp);
        statement.bindLong(6, entity.getReferenceMonth());
        statement.bindLong(7, entity.getReferenceYear());
        final int _tmp_1 = entity.isRecurring() ? 1 : 0;
        statement.bindLong(8, _tmp_1);
        if (entity.getRecurrenceFrequency() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getRecurrenceFrequency());
        }
        if (entity.getRecurrenceEndDate() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getRecurrenceEndDate());
        }
        if (entity.getInstallmentInfo() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getInstallmentInfo());
        }
        if (entity.getTotalInstallments() == null) {
          statement.bindNull(12);
        } else {
          statement.bindLong(12, entity.getTotalInstallments());
        }
        if (entity.getCurrentInstallment() == null) {
          statement.bindNull(13);
        } else {
          statement.bindLong(13, entity.getCurrentInstallment());
        }
      }
    };
    this.__insertionAdapterOfVariableExpense = new EntityInsertionAdapter<VariableExpense>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `variable_expenses` (`id`,`place`,`category`,`amount`,`date`,`description`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final VariableExpense entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getPlace());
        statement.bindString(3, entity.getCategory());
        statement.bindDouble(4, entity.getAmount());
        statement.bindLong(5, entity.getDate());
        if (entity.getDescription() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getDescription());
        }
      }
    };
    this.__insertionAdapterOfIncome = new EntityInsertionAdapter<Income>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `incomes` (`id`,`source`,`amount`,`date`,`referenceMonth`,`referenceYear`,`isRecurring`,`recurrenceFrequency`,`recurrenceEndDate`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Income entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getSource());
        statement.bindDouble(3, entity.getAmount());
        statement.bindLong(4, entity.getDate());
        statement.bindLong(5, entity.getReferenceMonth());
        statement.bindLong(6, entity.getReferenceYear());
        final int _tmp = entity.isRecurring() ? 1 : 0;
        statement.bindLong(7, _tmp);
        if (entity.getRecurrenceFrequency() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getRecurrenceFrequency());
        }
        if (entity.getRecurrenceEndDate() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getRecurrenceEndDate());
        }
      }
    };
    this.__insertionAdapterOfProcessedMonth = new EntityInsertionAdapter<ProcessedMonth>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `processed_months` (`monthYearId`) VALUES (?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProcessedMonth entity) {
        statement.bindString(1, entity.getMonthYearId());
      }
    };
    this.__deletionAdapterOfFixedExpense = new EntityDeletionOrUpdateAdapter<FixedExpense>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `fixed_expenses` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FixedExpense entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__deletionAdapterOfVariableExpense = new EntityDeletionOrUpdateAdapter<VariableExpense>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `variable_expenses` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final VariableExpense entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__deletionAdapterOfIncome = new EntityDeletionOrUpdateAdapter<Income>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `incomes` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Income entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfFixedExpense = new EntityDeletionOrUpdateAdapter<FixedExpense>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `fixed_expenses` SET `id` = ?,`name` = ?,`amount` = ?,`dueDate` = ?,`isPaid` = ?,`referenceMonth` = ?,`referenceYear` = ?,`isRecurring` = ?,`recurrenceFrequency` = ?,`recurrenceEndDate` = ?,`installmentInfo` = ?,`totalInstallments` = ?,`currentInstallment` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FixedExpense entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindDouble(3, entity.getAmount());
        statement.bindLong(4, entity.getDueDate());
        final int _tmp = entity.isPaid() ? 1 : 0;
        statement.bindLong(5, _tmp);
        statement.bindLong(6, entity.getReferenceMonth());
        statement.bindLong(7, entity.getReferenceYear());
        final int _tmp_1 = entity.isRecurring() ? 1 : 0;
        statement.bindLong(8, _tmp_1);
        if (entity.getRecurrenceFrequency() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getRecurrenceFrequency());
        }
        if (entity.getRecurrenceEndDate() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getRecurrenceEndDate());
        }
        if (entity.getInstallmentInfo() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getInstallmentInfo());
        }
        if (entity.getTotalInstallments() == null) {
          statement.bindNull(12);
        } else {
          statement.bindLong(12, entity.getTotalInstallments());
        }
        if (entity.getCurrentInstallment() == null) {
          statement.bindNull(13);
        } else {
          statement.bindLong(13, entity.getCurrentInstallment());
        }
        statement.bindLong(14, entity.getId());
      }
    };
    this.__updateAdapterOfVariableExpense = new EntityDeletionOrUpdateAdapter<VariableExpense>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `variable_expenses` SET `id` = ?,`place` = ?,`category` = ?,`amount` = ?,`date` = ?,`description` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final VariableExpense entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getPlace());
        statement.bindString(3, entity.getCategory());
        statement.bindDouble(4, entity.getAmount());
        statement.bindLong(5, entity.getDate());
        if (entity.getDescription() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getDescription());
        }
        statement.bindLong(7, entity.getId());
      }
    };
    this.__updateAdapterOfIncome = new EntityDeletionOrUpdateAdapter<Income>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `incomes` SET `id` = ?,`source` = ?,`amount` = ?,`date` = ?,`referenceMonth` = ?,`referenceYear` = ?,`isRecurring` = ?,`recurrenceFrequency` = ?,`recurrenceEndDate` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Income entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getSource());
        statement.bindDouble(3, entity.getAmount());
        statement.bindLong(4, entity.getDate());
        statement.bindLong(5, entity.getReferenceMonth());
        statement.bindLong(6, entity.getReferenceYear());
        final int _tmp = entity.isRecurring() ? 1 : 0;
        statement.bindLong(7, _tmp);
        if (entity.getRecurrenceFrequency() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getRecurrenceFrequency());
        }
        if (entity.getRecurrenceEndDate() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getRecurrenceEndDate());
        }
        statement.bindLong(10, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteFutureFixedExpenses = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM fixed_expenses WHERE name = ? AND amount = ? AND isRecurring = 1 AND (referenceYear > ? OR (referenceYear = ? AND referenceMonth > ?))";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteFutureIncomes = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM incomes WHERE source = ? AND amount = ? AND isRecurring = 1 AND (referenceYear > ? OR (referenceYear = ? AND referenceMonth > ?))";
        return _query;
      }
    };
  }

  @Override
  public Object insertFixedExpense(final FixedExpense expense,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfFixedExpense.insert(expense);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertFixedExpenses(final List<FixedExpense> expenses,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfFixedExpense.insert(expenses);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertVariableExpense(final VariableExpense expense,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfVariableExpense.insert(expense);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertIncome(final Income income, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfIncome.insert(income);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertIncomes(final List<Income> incomes,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfIncome.insert(incomes);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertProcessedMonth(final ProcessedMonth processedMonth,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfProcessedMonth.insert(processedMonth);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteFixedExpense(final FixedExpense expense,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfFixedExpense.handle(expense);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteVariableExpense(final VariableExpense expense,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfVariableExpense.handle(expense);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteIncome(final Income income, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfIncome.handle(income);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateFixedExpense(final FixedExpense expense,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfFixedExpense.handle(expense);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateVariableExpense(final VariableExpense expense,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfVariableExpense.handle(expense);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateIncome(final Income income, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfIncome.handle(income);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteFutureFixedExpenses(final String name, final double amount, final int month,
      final int year, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteFutureFixedExpenses.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, name);
        _argIndex = 2;
        _stmt.bindDouble(_argIndex, amount);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, year);
        _argIndex = 4;
        _stmt.bindLong(_argIndex, year);
        _argIndex = 5;
        _stmt.bindLong(_argIndex, month);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteFutureFixedExpenses.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteFutureIncomes(final String source, final double amount, final int month,
      final int year, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteFutureIncomes.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, source);
        _argIndex = 2;
        _stmt.bindDouble(_argIndex, amount);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, year);
        _argIndex = 4;
        _stmt.bindLong(_argIndex, year);
        _argIndex = 5;
        _stmt.bindLong(_argIndex, month);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteFutureIncomes.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<FixedExpense>> getFixedExpensesByMonth(final int month, final int year) {
    final String _sql = "SELECT * FROM fixed_expenses WHERE referenceMonth = ? AND referenceYear = ? ORDER BY dueDate ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, month);
    _argIndex = 2;
    _statement.bindLong(_argIndex, year);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fixed_expenses"}, new Callable<List<FixedExpense>>() {
      @Override
      @NonNull
      public List<FixedExpense> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfIsPaid = CursorUtil.getColumnIndexOrThrow(_cursor, "isPaid");
          final int _cursorIndexOfReferenceMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceMonth");
          final int _cursorIndexOfReferenceYear = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceYear");
          final int _cursorIndexOfIsRecurring = CursorUtil.getColumnIndexOrThrow(_cursor, "isRecurring");
          final int _cursorIndexOfRecurrenceFrequency = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrenceFrequency");
          final int _cursorIndexOfRecurrenceEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrenceEndDate");
          final int _cursorIndexOfInstallmentInfo = CursorUtil.getColumnIndexOrThrow(_cursor, "installmentInfo");
          final int _cursorIndexOfTotalInstallments = CursorUtil.getColumnIndexOrThrow(_cursor, "totalInstallments");
          final int _cursorIndexOfCurrentInstallment = CursorUtil.getColumnIndexOrThrow(_cursor, "currentInstallment");
          final List<FixedExpense> _result = new ArrayList<FixedExpense>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FixedExpense _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final long _tmpDueDate;
            _tmpDueDate = _cursor.getLong(_cursorIndexOfDueDate);
            final boolean _tmpIsPaid;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPaid);
            _tmpIsPaid = _tmp != 0;
            final int _tmpReferenceMonth;
            _tmpReferenceMonth = _cursor.getInt(_cursorIndexOfReferenceMonth);
            final int _tmpReferenceYear;
            _tmpReferenceYear = _cursor.getInt(_cursorIndexOfReferenceYear);
            final boolean _tmpIsRecurring;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsRecurring);
            _tmpIsRecurring = _tmp_1 != 0;
            final String _tmpRecurrenceFrequency;
            if (_cursor.isNull(_cursorIndexOfRecurrenceFrequency)) {
              _tmpRecurrenceFrequency = null;
            } else {
              _tmpRecurrenceFrequency = _cursor.getString(_cursorIndexOfRecurrenceFrequency);
            }
            final Long _tmpRecurrenceEndDate;
            if (_cursor.isNull(_cursorIndexOfRecurrenceEndDate)) {
              _tmpRecurrenceEndDate = null;
            } else {
              _tmpRecurrenceEndDate = _cursor.getLong(_cursorIndexOfRecurrenceEndDate);
            }
            final String _tmpInstallmentInfo;
            if (_cursor.isNull(_cursorIndexOfInstallmentInfo)) {
              _tmpInstallmentInfo = null;
            } else {
              _tmpInstallmentInfo = _cursor.getString(_cursorIndexOfInstallmentInfo);
            }
            final Integer _tmpTotalInstallments;
            if (_cursor.isNull(_cursorIndexOfTotalInstallments)) {
              _tmpTotalInstallments = null;
            } else {
              _tmpTotalInstallments = _cursor.getInt(_cursorIndexOfTotalInstallments);
            }
            final Integer _tmpCurrentInstallment;
            if (_cursor.isNull(_cursorIndexOfCurrentInstallment)) {
              _tmpCurrentInstallment = null;
            } else {
              _tmpCurrentInstallment = _cursor.getInt(_cursorIndexOfCurrentInstallment);
            }
            _item = new FixedExpense(_tmpId,_tmpName,_tmpAmount,_tmpDueDate,_tmpIsPaid,_tmpReferenceMonth,_tmpReferenceYear,_tmpIsRecurring,_tmpRecurrenceFrequency,_tmpRecurrenceEndDate,_tmpInstallmentInfo,_tmpTotalInstallments,_tmpCurrentInstallment);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getRecurringFixedExpenses(final int month, final int year,
      final Continuation<? super List<FixedExpense>> $completion) {
    final String _sql = "SELECT * FROM fixed_expenses WHERE isRecurring = 1 AND referenceMonth = ? AND referenceYear = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, month);
    _argIndex = 2;
    _statement.bindLong(_argIndex, year);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<FixedExpense>>() {
      @Override
      @NonNull
      public List<FixedExpense> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfIsPaid = CursorUtil.getColumnIndexOrThrow(_cursor, "isPaid");
          final int _cursorIndexOfReferenceMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceMonth");
          final int _cursorIndexOfReferenceYear = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceYear");
          final int _cursorIndexOfIsRecurring = CursorUtil.getColumnIndexOrThrow(_cursor, "isRecurring");
          final int _cursorIndexOfRecurrenceFrequency = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrenceFrequency");
          final int _cursorIndexOfRecurrenceEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrenceEndDate");
          final int _cursorIndexOfInstallmentInfo = CursorUtil.getColumnIndexOrThrow(_cursor, "installmentInfo");
          final int _cursorIndexOfTotalInstallments = CursorUtil.getColumnIndexOrThrow(_cursor, "totalInstallments");
          final int _cursorIndexOfCurrentInstallment = CursorUtil.getColumnIndexOrThrow(_cursor, "currentInstallment");
          final List<FixedExpense> _result = new ArrayList<FixedExpense>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FixedExpense _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final long _tmpDueDate;
            _tmpDueDate = _cursor.getLong(_cursorIndexOfDueDate);
            final boolean _tmpIsPaid;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPaid);
            _tmpIsPaid = _tmp != 0;
            final int _tmpReferenceMonth;
            _tmpReferenceMonth = _cursor.getInt(_cursorIndexOfReferenceMonth);
            final int _tmpReferenceYear;
            _tmpReferenceYear = _cursor.getInt(_cursorIndexOfReferenceYear);
            final boolean _tmpIsRecurring;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsRecurring);
            _tmpIsRecurring = _tmp_1 != 0;
            final String _tmpRecurrenceFrequency;
            if (_cursor.isNull(_cursorIndexOfRecurrenceFrequency)) {
              _tmpRecurrenceFrequency = null;
            } else {
              _tmpRecurrenceFrequency = _cursor.getString(_cursorIndexOfRecurrenceFrequency);
            }
            final Long _tmpRecurrenceEndDate;
            if (_cursor.isNull(_cursorIndexOfRecurrenceEndDate)) {
              _tmpRecurrenceEndDate = null;
            } else {
              _tmpRecurrenceEndDate = _cursor.getLong(_cursorIndexOfRecurrenceEndDate);
            }
            final String _tmpInstallmentInfo;
            if (_cursor.isNull(_cursorIndexOfInstallmentInfo)) {
              _tmpInstallmentInfo = null;
            } else {
              _tmpInstallmentInfo = _cursor.getString(_cursorIndexOfInstallmentInfo);
            }
            final Integer _tmpTotalInstallments;
            if (_cursor.isNull(_cursorIndexOfTotalInstallments)) {
              _tmpTotalInstallments = null;
            } else {
              _tmpTotalInstallments = _cursor.getInt(_cursorIndexOfTotalInstallments);
            }
            final Integer _tmpCurrentInstallment;
            if (_cursor.isNull(_cursorIndexOfCurrentInstallment)) {
              _tmpCurrentInstallment = null;
            } else {
              _tmpCurrentInstallment = _cursor.getInt(_cursorIndexOfCurrentInstallment);
            }
            _item = new FixedExpense(_tmpId,_tmpName,_tmpAmount,_tmpDueDate,_tmpIsPaid,_tmpReferenceMonth,_tmpReferenceYear,_tmpIsRecurring,_tmpRecurrenceFrequency,_tmpRecurrenceEndDate,_tmpInstallmentInfo,_tmpTotalInstallments,_tmpCurrentInstallment);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<VariableExpense>> getVariableExpensesByDateRange(final long startOfMonth,
      final long endOfMonth) {
    final String _sql = "SELECT * FROM variable_expenses WHERE date >= ? AND date <= ? ORDER BY date DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, startOfMonth);
    _argIndex = 2;
    _statement.bindLong(_argIndex, endOfMonth);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"variable_expenses"}, new Callable<List<VariableExpense>>() {
      @Override
      @NonNull
      public List<VariableExpense> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPlace = CursorUtil.getColumnIndexOrThrow(_cursor, "place");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final List<VariableExpense> _result = new ArrayList<VariableExpense>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final VariableExpense _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpPlace;
            _tmpPlace = _cursor.getString(_cursorIndexOfPlace);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final long _tmpDate;
            _tmpDate = _cursor.getLong(_cursorIndexOfDate);
            final String _tmpDescription;
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _tmpDescription = null;
            } else {
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            }
            _item = new VariableExpense(_tmpId,_tmpPlace,_tmpCategory,_tmpAmount,_tmpDate,_tmpDescription);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<Income>> getIncomesByMonth(final int month, final int year) {
    final String _sql = "SELECT * FROM incomes WHERE referenceMonth = ? AND referenceYear = ? ORDER BY date DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, month);
    _argIndex = 2;
    _statement.bindLong(_argIndex, year);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"incomes"}, new Callable<List<Income>>() {
      @Override
      @NonNull
      public List<Income> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfReferenceMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceMonth");
          final int _cursorIndexOfReferenceYear = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceYear");
          final int _cursorIndexOfIsRecurring = CursorUtil.getColumnIndexOrThrow(_cursor, "isRecurring");
          final int _cursorIndexOfRecurrenceFrequency = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrenceFrequency");
          final int _cursorIndexOfRecurrenceEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrenceEndDate");
          final List<Income> _result = new ArrayList<Income>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Income _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final long _tmpDate;
            _tmpDate = _cursor.getLong(_cursorIndexOfDate);
            final int _tmpReferenceMonth;
            _tmpReferenceMonth = _cursor.getInt(_cursorIndexOfReferenceMonth);
            final int _tmpReferenceYear;
            _tmpReferenceYear = _cursor.getInt(_cursorIndexOfReferenceYear);
            final boolean _tmpIsRecurring;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsRecurring);
            _tmpIsRecurring = _tmp != 0;
            final String _tmpRecurrenceFrequency;
            if (_cursor.isNull(_cursorIndexOfRecurrenceFrequency)) {
              _tmpRecurrenceFrequency = null;
            } else {
              _tmpRecurrenceFrequency = _cursor.getString(_cursorIndexOfRecurrenceFrequency);
            }
            final Long _tmpRecurrenceEndDate;
            if (_cursor.isNull(_cursorIndexOfRecurrenceEndDate)) {
              _tmpRecurrenceEndDate = null;
            } else {
              _tmpRecurrenceEndDate = _cursor.getLong(_cursorIndexOfRecurrenceEndDate);
            }
            _item = new Income(_tmpId,_tmpSource,_tmpAmount,_tmpDate,_tmpReferenceMonth,_tmpReferenceYear,_tmpIsRecurring,_tmpRecurrenceFrequency,_tmpRecurrenceEndDate);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getRecurringIncomes(final int month, final int year,
      final Continuation<? super List<Income>> $completion) {
    final String _sql = "SELECT * FROM incomes WHERE isRecurring = 1 AND referenceMonth = ? AND referenceYear = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, month);
    _argIndex = 2;
    _statement.bindLong(_argIndex, year);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Income>>() {
      @Override
      @NonNull
      public List<Income> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfReferenceMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceMonth");
          final int _cursorIndexOfReferenceYear = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceYear");
          final int _cursorIndexOfIsRecurring = CursorUtil.getColumnIndexOrThrow(_cursor, "isRecurring");
          final int _cursorIndexOfRecurrenceFrequency = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrenceFrequency");
          final int _cursorIndexOfRecurrenceEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "recurrenceEndDate");
          final List<Income> _result = new ArrayList<Income>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Income _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final long _tmpDate;
            _tmpDate = _cursor.getLong(_cursorIndexOfDate);
            final int _tmpReferenceMonth;
            _tmpReferenceMonth = _cursor.getInt(_cursorIndexOfReferenceMonth);
            final int _tmpReferenceYear;
            _tmpReferenceYear = _cursor.getInt(_cursorIndexOfReferenceYear);
            final boolean _tmpIsRecurring;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsRecurring);
            _tmpIsRecurring = _tmp != 0;
            final String _tmpRecurrenceFrequency;
            if (_cursor.isNull(_cursorIndexOfRecurrenceFrequency)) {
              _tmpRecurrenceFrequency = null;
            } else {
              _tmpRecurrenceFrequency = _cursor.getString(_cursorIndexOfRecurrenceFrequency);
            }
            final Long _tmpRecurrenceEndDate;
            if (_cursor.isNull(_cursorIndexOfRecurrenceEndDate)) {
              _tmpRecurrenceEndDate = null;
            } else {
              _tmpRecurrenceEndDate = _cursor.getLong(_cursorIndexOfRecurrenceEndDate);
            }
            _item = new Income(_tmpId,_tmpSource,_tmpAmount,_tmpDate,_tmpReferenceMonth,_tmpReferenceYear,_tmpIsRecurring,_tmpRecurrenceFrequency,_tmpRecurrenceEndDate);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object isMonthProcessed(final String monthYearId,
      final Continuation<? super Boolean> $completion) {
    final String _sql = "SELECT EXISTS(SELECT 1 FROM processed_months WHERE monthYearId = ?)";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, monthYearId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Boolean>() {
      @Override
      @NonNull
      public Boolean call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Boolean _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp != 0;
          } else {
            _result = false;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
