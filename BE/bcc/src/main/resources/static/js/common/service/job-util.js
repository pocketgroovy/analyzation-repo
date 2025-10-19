(function(){
	'use strict';
	var app = angular.module('BijinApp');
	app.service('jobUtilService', function() {
		
		/**
		 * form情報からDate型を出力
		 */
		this.convertFormToDate = function(date, hour, min) {
            // 日付・時・分をひとつのDate型の値に纏める
            if (!date) return null;
            return moment(Date.parse(date) + (parseInt(hour, 10) * 3600000) + (parseInt(min, 10) * 60000))._d;
        }
		
		/**
		 * Date型をformに使える形に変換
		 */
		this.convertDateToForm = function(dateType) {

            // Date型の値を日付・時・分に分解する
            if (dateType) {
                var date = new Date(dateType);
                return {
                    date: date.getFullYear() + "/" + (date.getMonth() + 1) + "/" + date.getDate(),
                    hour:  date.getHours(),
                    min: date.getMinutes()
                };
            }
        }

        
		// job ID の文字列有効チェック
		this.isAvailableJobId = function(jobId) {
			var available = false;
			if (isNaN(jobId)) {
				if (jobId.search(/^(OF|JB|PJ|PO|AJ|AO)\d+$/i) !== -1) {
					available = true;
				}
			} else {
				available = true;
			}
			return available;
		}

        // job ID の有効部分を取得
        this.extractJobId = function(jobId) {
			var idString = null;
			if (isNaN(jobId)) {
				if (jobId.match(/^(OF|JB|PJ|PO|AJ|AO)(\d+)$/i)) {
					idString = RegExp.$2;
				}
			} else {
				idString = jobId;
			}
			return idString;
        }
        
        // job tokenからパスワードと対になるURLを生成
        this.generateUrlWithPasswordByJobToken = function(jobToken) {
        		if (jobToken != 'undefined' && jobToken != null) {
        			var url = '';
        			var pass = '';
        			for (var i = 0; i < jobToken.length; i++) {
        				(i % 2 == 0) ? url += jobToken[i] : pass += jobToken[i];
        			}
        			
        			return {url: url, password: pass};
        		} else {
        			return '';
        		}
        }
        
        // 今日がのDateからn日後以内であればtrue
        this.isInDate = function(compareDate, add) {
			if (add == null) {
				add = 28; // default ４週間後
			}
			var compareDate = new Date(compareDate);
            compareDate.setDate(compareDate.getDate() + add);
            var today = new Date();
            var inDate = (compareDate.getTime() < today.getTime()) ? false : true;
        	
            return inDate;
        }
        
        // 本日がjobのworkEndDatetimeから指定日以降かチェック。以降ならtrue
        this.canDisplaySubscriber = function(job, add) {
        		return this.isInDate(job.workEndDatetime, add);
        }
        
        
        /**
         * DBから取得した「依頼主が用意するもの」に「その他」が入っているか判断
         */
        this.hasEtcInClientPreparation = function(clientPreparation) {

            if (clientPreparation != void 0 && clientPreparation != null && (typeof(clientPreparation) == "string" || clientPreparation instanceof String)) {
                var clientPreparationArr = clientPreparation.split(',');
                return (clientPreparationArr[0] == 0) ? false : true;
            } else {
                return false;
            }
        }
        
        /**
         * DBから取得した「依頼主が用意するもの」を表示用に整形
         */
        this.displayClientPreparation = function(clientPreparation) {

            if (clientPreparation != void 0 && clientPreparation != null && (typeof(clientPreparation) == "string" || clientPreparation instanceof String)) {

                var clientPreparationArr = clientPreparation.split(',');
                var textArray = [];
                for (var i = 0; i < clientPreparationArr.length; i++) {
                    var tmp = (parseInt(clientPreparationArr[i]) == 1) ? true : false;
                    if (tmp) {
                        var text = '';
                        if (i == 0) {
                            text = 'その他';
                        }
                        else if (i == 1) {
                            text = 'なし'
                        }
                        else if (i == 2) {
                            text = '衣装';
                        }
                        else if (i == 3) {
                            text = 'ヘアメイク';
                        }
                        else if (i == 4) {
                            text = '昼食';
                        }
                        else if (i == 5) {
                            text = '宿泊施設';
                        }
                        else if (i == 6) {
                            text = '機材';
                        }
                        else if (i == 7) {
                            text = 'PA エンジニア';
                        }
                        else if (i == 8) {
                            text = 'マイク';
                        }
                        textArray.push(text);
                    }
                }
                return textArray.join('、');
            } else {
                return "";
            }
        }
        
        
        
    });
})();