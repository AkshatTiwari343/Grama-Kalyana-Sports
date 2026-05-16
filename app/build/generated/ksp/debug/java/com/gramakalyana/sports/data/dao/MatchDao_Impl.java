package com.gramakalyana.sports.data.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.gramakalyana.sports.data.entity.Match;
import java.lang.Class;
import java.lang.Exception;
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
public final class MatchDao_Impl implements MatchDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Match> __insertionAdapterOfMatch;

  private final EntityDeletionOrUpdateAdapter<Match> __updateAdapterOfMatch;

  public MatchDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMatch = new EntityInsertionAdapter<Match>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `matches` (`id`,`tournamentId`,`team1Id`,`team2Id`,`status`,`team1Score`,`team2Score`,`extraStats`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Match entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getTournamentId());
        statement.bindLong(3, entity.getTeam1Id());
        statement.bindLong(4, entity.getTeam2Id());
        statement.bindString(5, entity.getStatus());
        statement.bindLong(6, entity.getTeam1Score());
        statement.bindLong(7, entity.getTeam2Score());
        if (entity.getExtraStats() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getExtraStats());
        }
      }
    };
    this.__updateAdapterOfMatch = new EntityDeletionOrUpdateAdapter<Match>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `matches` SET `id` = ?,`tournamentId` = ?,`team1Id` = ?,`team2Id` = ?,`status` = ?,`team1Score` = ?,`team2Score` = ?,`extraStats` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Match entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getTournamentId());
        statement.bindLong(3, entity.getTeam1Id());
        statement.bindLong(4, entity.getTeam2Id());
        statement.bindString(5, entity.getStatus());
        statement.bindLong(6, entity.getTeam1Score());
        statement.bindLong(7, entity.getTeam2Score());
        if (entity.getExtraStats() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getExtraStats());
        }
        statement.bindLong(9, entity.getId());
      }
    };
  }

  @Override
  public Object insert(final Match match, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfMatch.insertAndReturnId(match);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final Match match, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfMatch.handle(match);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Match>> getAllMatches() {
    final String _sql = "SELECT * FROM matches";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"matches"}, new Callable<List<Match>>() {
      @Override
      @NonNull
      public List<Match> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTournamentId = CursorUtil.getColumnIndexOrThrow(_cursor, "tournamentId");
          final int _cursorIndexOfTeam1Id = CursorUtil.getColumnIndexOrThrow(_cursor, "team1Id");
          final int _cursorIndexOfTeam2Id = CursorUtil.getColumnIndexOrThrow(_cursor, "team2Id");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfTeam1Score = CursorUtil.getColumnIndexOrThrow(_cursor, "team1Score");
          final int _cursorIndexOfTeam2Score = CursorUtil.getColumnIndexOrThrow(_cursor, "team2Score");
          final int _cursorIndexOfExtraStats = CursorUtil.getColumnIndexOrThrow(_cursor, "extraStats");
          final List<Match> _result = new ArrayList<Match>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Match _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTournamentId;
            _tmpTournamentId = _cursor.getLong(_cursorIndexOfTournamentId);
            final long _tmpTeam1Id;
            _tmpTeam1Id = _cursor.getLong(_cursorIndexOfTeam1Id);
            final long _tmpTeam2Id;
            _tmpTeam2Id = _cursor.getLong(_cursorIndexOfTeam2Id);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpTeam1Score;
            _tmpTeam1Score = _cursor.getInt(_cursorIndexOfTeam1Score);
            final int _tmpTeam2Score;
            _tmpTeam2Score = _cursor.getInt(_cursorIndexOfTeam2Score);
            final String _tmpExtraStats;
            if (_cursor.isNull(_cursorIndexOfExtraStats)) {
              _tmpExtraStats = null;
            } else {
              _tmpExtraStats = _cursor.getString(_cursorIndexOfExtraStats);
            }
            _item = new Match(_tmpId,_tmpTournamentId,_tmpTeam1Id,_tmpTeam2Id,_tmpStatus,_tmpTeam1Score,_tmpTeam2Score,_tmpExtraStats);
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
  public Flow<List<Match>> getMatchesForTournament(final long tournamentId) {
    final String _sql = "SELECT * FROM matches WHERE tournamentId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, tournamentId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"matches"}, new Callable<List<Match>>() {
      @Override
      @NonNull
      public List<Match> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTournamentId = CursorUtil.getColumnIndexOrThrow(_cursor, "tournamentId");
          final int _cursorIndexOfTeam1Id = CursorUtil.getColumnIndexOrThrow(_cursor, "team1Id");
          final int _cursorIndexOfTeam2Id = CursorUtil.getColumnIndexOrThrow(_cursor, "team2Id");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfTeam1Score = CursorUtil.getColumnIndexOrThrow(_cursor, "team1Score");
          final int _cursorIndexOfTeam2Score = CursorUtil.getColumnIndexOrThrow(_cursor, "team2Score");
          final int _cursorIndexOfExtraStats = CursorUtil.getColumnIndexOrThrow(_cursor, "extraStats");
          final List<Match> _result = new ArrayList<Match>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Match _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTournamentId;
            _tmpTournamentId = _cursor.getLong(_cursorIndexOfTournamentId);
            final long _tmpTeam1Id;
            _tmpTeam1Id = _cursor.getLong(_cursorIndexOfTeam1Id);
            final long _tmpTeam2Id;
            _tmpTeam2Id = _cursor.getLong(_cursorIndexOfTeam2Id);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpTeam1Score;
            _tmpTeam1Score = _cursor.getInt(_cursorIndexOfTeam1Score);
            final int _tmpTeam2Score;
            _tmpTeam2Score = _cursor.getInt(_cursorIndexOfTeam2Score);
            final String _tmpExtraStats;
            if (_cursor.isNull(_cursorIndexOfExtraStats)) {
              _tmpExtraStats = null;
            } else {
              _tmpExtraStats = _cursor.getString(_cursorIndexOfExtraStats);
            }
            _item = new Match(_tmpId,_tmpTournamentId,_tmpTeam1Id,_tmpTeam2Id,_tmpStatus,_tmpTeam1Score,_tmpTeam2Score,_tmpExtraStats);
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
  public Flow<Match> getMatchById(final long matchId) {
    final String _sql = "SELECT * FROM matches WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, matchId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"matches"}, new Callable<Match>() {
      @Override
      @NonNull
      public Match call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTournamentId = CursorUtil.getColumnIndexOrThrow(_cursor, "tournamentId");
          final int _cursorIndexOfTeam1Id = CursorUtil.getColumnIndexOrThrow(_cursor, "team1Id");
          final int _cursorIndexOfTeam2Id = CursorUtil.getColumnIndexOrThrow(_cursor, "team2Id");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfTeam1Score = CursorUtil.getColumnIndexOrThrow(_cursor, "team1Score");
          final int _cursorIndexOfTeam2Score = CursorUtil.getColumnIndexOrThrow(_cursor, "team2Score");
          final int _cursorIndexOfExtraStats = CursorUtil.getColumnIndexOrThrow(_cursor, "extraStats");
          final Match _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTournamentId;
            _tmpTournamentId = _cursor.getLong(_cursorIndexOfTournamentId);
            final long _tmpTeam1Id;
            _tmpTeam1Id = _cursor.getLong(_cursorIndexOfTeam1Id);
            final long _tmpTeam2Id;
            _tmpTeam2Id = _cursor.getLong(_cursorIndexOfTeam2Id);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpTeam1Score;
            _tmpTeam1Score = _cursor.getInt(_cursorIndexOfTeam1Score);
            final int _tmpTeam2Score;
            _tmpTeam2Score = _cursor.getInt(_cursorIndexOfTeam2Score);
            final String _tmpExtraStats;
            if (_cursor.isNull(_cursorIndexOfExtraStats)) {
              _tmpExtraStats = null;
            } else {
              _tmpExtraStats = _cursor.getString(_cursorIndexOfExtraStats);
            }
            _result = new Match(_tmpId,_tmpTournamentId,_tmpTeam1Id,_tmpTeam2Id,_tmpStatus,_tmpTeam1Score,_tmpTeam2Score,_tmpExtraStats);
          } else {
            _result = null;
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
