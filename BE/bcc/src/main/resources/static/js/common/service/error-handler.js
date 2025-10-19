(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('errorHandler', ['bootstrapModal', '$window', function(bootstrapModal, $window) {
        return {
            handle : function(err) {
                var contents = '';
                var message = '';
                var errorMessage = '';
                var sorry = '時間をおいてもう一度操作してください。';
                var status = err.status;
                switch (status) {
                    case 400:
                        contents = 'リクエストの内容が不正です<br /><br />';
                        break;
                    case 404:
                        contents = 'リソースが見つかりません<br /><br />';
                        break;
                    case 409:
                        contents = '他のユーザーによりデータが変更されています<br /><br />';
                        break;
                    case 412:
                        contents = '重複しているデータが存在するため、処理を完了できませんでした。<br /><br />';
                        sorry = '入力した内容をご確認ください。';
                        break;
                    case 422:
                    	message = err.data.text + '<br /><br />';
                    	for (var i=0 ;i<err.data.errors.length;i++){
                    		console.log(i);
                    		errorMessage = err.data.errors[i].message + '<br />';
                        }
                        sorry = '';
                        break;
                }

                contents += status + '&nbsp;<br />';
                contents += message + errorMessage + sorry;

                bootstrapModal.alert(contents, '<b>エラーが発生しました</b>').result.then(function () {
                    // $window.location.reload();
                });
            },
            castUiHandle : function(err) {
                var contents = '';
                var message = '';
                var errorMessage = '';
                var sorry = '時間をおいてもう一度操作してください。';
                var status = err.status;
                switch (status) {
                    case 400:
                        contents = 'リクエストの内容が不正です<br /><br />';
                        break;
                    case 404:
                        contents = 'リソースが見つかりません<br /><br />';
                        break;
                    case 409:
                        contents = '他のユーザーによりデータが変更されています<br /><br />';
                        break;
                    case 412:
                        contents = '重複しているデータが存在するため、処理を完了できませんでした。<br /><br />';
                        sorry = '入力した内容をご確認ください。';
                        break;
                    case 422:
                    	message = err.data.text + '<br /><br />';
                    	for (var i=0 ;i<err.data.errors.length;i++){
                    		console.log(i);
                    		errorMessage = err.data.errors[i].message + '<br />';
                        }
                        sorry = '';
                        break;
                }

                contents += status + '&nbsp;<br />';
                contents += message + errorMessage + sorry;

                bootstrapModal.castUiAlert(contents, 'エラーが発生しました', '閉じる').result.then(function () {
                });
            }
        }
    }]);
})();