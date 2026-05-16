package com.gramakalyana.sports.data.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.gramakalyana.sports.data.entity.Team;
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
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class TeamDao_Impl implements TeamDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Team> __insertionAdapterOfTeam;

  public TeamDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTeam = new EntityInsertionAdapter<Team>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `teams` (`id`,`tournamentId`,`name`,`logoUri`) VALUES (nullif(?, 0),?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Team entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getTournamentId());
        statement.bindString(3, entity.getName());
        if (entity.getLogoUri() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getLogoUri());
        }
      }
    };
  }

  @Override
  public Object insert(final Team team, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfTeam.insertAndReturnId(team);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Team>> getAllTeams() {
    final String _sql = "SELECT * FROM teams";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"teams"}, new Callable<List<Team>>() {
      @Override
      @NonNull
      public List<Team> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTournamentId = CursorUtil.getColumnIndexOrThrow(_cursor, "tournamentId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfLogoUri = CursorUtil.getColumnIndexOrThrow(_cursor, "logoUri");
          final List<Team> _result = new ArrayList<Team>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Team _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTournamentId;
            _tmpTournamentId = _cursor.getLong(_cursorIndexOfTournamentId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpLogoUri;
            if (_cursor.isNull(_cursorIndexOfLogoUri)) {
              _tmpLogoUri = null;
            } else {
              _tmpLogoUri = _cursor.getString(_cursorIndexOfLogoUri);
            }
            _item = new Team(_tmpId,_tmpTournamentId,_tmpName,_tmpLogoUri);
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
  public Flow<List<Team>> getTeamsForTournament(final long tournamentId) {
    final String _sql = "SELECT * FROM teams WHERE tournamentId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, tournamentId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"teams"}, new Callable<List<Team>>() {
      @Override
      @NonNull
      public List<Team> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTournamentId = CursorUtil.getColumnIndexOrThrow(_cursor, "tournamentId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfLogoUri = CursorUtil.getColumnIndexOrThrow(_cursor, "logoUri");
          final List<Team> _result = new ArrayList<Team>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Team _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTournamentId;
            _tmpTournamentId = _cursor.getLong(_cursorIndexOfTournamentId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpLogoUri;
            if (_cursor.isNull(_cursorIndexOfLogoUri)) {
              _tmpLogoUri = null;
            } else {
              _tmpLogoUri = _cursor.getString(_cursorIndexOfLogoUri);
            }
            _item = new Team(_tmpId,_tmpTournamentId,_tmpName,_tmpLogoUri);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
